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
import kotlin.random.Random

/**
 * Fully local NLP-powered quiz, analysis, evaluation, and tutor engine.
 * Works directly on ANY newly uploaded TXT, DOCX, PDF-extracted, or pasted study material —
 * zero hardcoded sample-only responses and zero silent fake placeholders.
 */
class PrototypeAiSimulator {

    private val stopWords = setOf(
        "the", "and", "for", "that", "this", "with", "from", "are", "was", "were", "have", "has",
        "had", "not", "but", "what", "all", "can", "will", "just", "should", "now", "also", "into",
        "than", "then", "them", "they", "their", "there", "these", "those", "been", "being", "its",
        "such", "only", "very", "more", "most", "some", "many", "each", "both", "about", "after",
        "before", "between", "through", "during", "while", "where", "when", "which", "who", "whom",
        "whose", "because", "could", "would", "shall", "might", "may", "must", "does", "did", "done",
        "using", "used", "uses", "make", "makes", "made", "called", "known", "like", "over", "under",
        "other", "another", "same", "different", "within", "without", "across", "along", "around",
        "toward", "towards", "well", "even", "here", "one", "two", "three", "first", "second", "third",
        "how", "why", "who", "our", "your", "his", "her", "out", "off", "per", "via", "etc", "page"
    )

    suspend fun analyzeTextNotes(rawText: String, suggestedTitle: String): NoteAnalysisResult {
        delay(450L)
        val clean = cleanText(rawText)
        val sentences = splitSentences(clean)
        val definitions = extractDefinitions(sentences)
        val keywords = extractTopKeywords(clean, limit = 16)

        val concepts = if (definitions.isNotEmpty()) {
            definitions.take(10)
        } else {
            // Fallback: pick strongest informative sentences anchored to prominent keyword
            sentences.take(8).mapNotNull { s ->
                val anchor = pickKeyTermInSentence(s, keywords) ?: return@mapNotNull null
                ConceptDefinition(term = anchor.replaceFirstChar(Char::uppercaseChar), definition = s)
            }
        }

        val topics = buildList<String> {
            concepts.forEach { c ->
                val t = c.term.trim()
                if (t.length in 3..34 && none { it.equals(t, ignoreCase = true) }) add(t)
            }
            keywords.forEach { kw ->
                val titleKw = kw.replaceFirstChar(Char::uppercaseChar)
                if (size < 6 && none { it.equals(titleKw, ignoreCase = true) }) add(titleKw)
            }
        }.take(6).ifEmpty {
            listOf(suggestedTitle.ifBlank { "Core Concepts" })
        }

        val summary = buildSummary(sentences, keywords)
        val keyFacts = selectKeyFacts(sentences, keywords, limit = 8)
        val sufficient = clean.length >= 30 && sentences.isNotEmpty()

        return NoteAnalysisResult(
            title = suggestedTitle.ifBlank { inferTitle(sentences, topics) },
            extractedText = clean,
            summary = summary,
            topics = topics,
            concepts = concepts,
            keyFacts = keyFacts,
            sufficientContent = sufficient,
            warningMessage = if (!sufficient) "Please provide a few complete sentences so questions can be generated from your notes." else null
        )
    }

    suspend fun generateQuiz(
        note: StudyNote,
        questionCount: Int,
        difficulty: Difficulty,
        questionTypes: Set<QuestionType>
    ): Pair<List<QuizQuestion>, String?> {
        delay(500L)
        val clean = cleanText(note.contentText)
        val sentences = splitSentences(clean)
        val keywords = extractTopKeywords(clean, limit = 24)
        val definitions = extractDefinitions(sentences).ifEmpty { note.concepts }
        val pool = generateDynamicPool(note, sentences, definitions, keywords)

        if (pool.isEmpty()) {
            return emptyList<QuizQuestion>() to "Not enough readable facts were found in \"${note.title}\". Please add more detailed notes."
        }

        val filtered = pool.filter { it.questionType in questionTypes }
        val usable = if (filtered.isNotEmpty()) filtered else pool

        // Group by type so we distribute fairly across user's chosen types
        val byType = usable.groupBy { it.questionType }.mapValues { it.value.shuffled().toMutableList() }
        val orderedTypes = questionTypes.filter { !byType[it].isNullOrEmpty() }
            .ifEmpty { byType.keys.toList() }

        val selected = mutableListOf<QuizQuestion>()
        var round = 0
        var typeCursor = 0
        while (selected.size < questionCount && round < questionCount * 4) {
            val t = orderedTypes[typeCursor % orderedTypes.size]
            val list = byType[t]
            if (!list.isNullOrEmpty()) {
                val base = list[round / orderedTypes.size % list.size]
                val pass = round / usable.size
                val diffLabel = if (difficulty == Difficulty.MIXED) {
                    listOf("Easy", "Medium", "Hard")[selected.size % 3]
                } else difficulty.label
                selected.add(
                    base.copy(
                        questionId = "q_${System.currentTimeMillis()}_${selected.size + 1}",
                        difficulty = diffLabel,
                        question = if (pass == 0 || selected.none { it.question == base.question }) {
                            base.question
                        } else {
                            "[Review] ${base.question}"
                        }
                    )
                )
            }
            typeCursor++
            round++
        }

        val warning = if (usable.size < questionCount) {
            "Generated from all ${usable.size} distinct facts extracted from your notes (some review repeats added)."
        } else null
        return selected to warning
    }

    suspend fun evaluateOpenAnswers(
        note: StudyNote,
        items: List<Pair<QuizQuestion, String>>
    ): Map<String, ShortAnswerGrade> {
        delay(350L)
        val result = mutableMapOf<String, ShortAnswerGrade>()
        for ((q, rawAnswer) in items) {
            val student = normalize(rawAnswer)
            val target = normalize(q.correctAnswer)
            val targetTokens = target.split(" ").filter { it.length >= 2 && it !in stopWords }.toSet()
                .ifEmpty { target.split(" ").filter { it.isNotBlank() }.toSet() }
            val studentTokens = student.split(" ").filter { it.isNotBlank() }.toSet()

            val matchedCount = targetTokens.count { t ->
                studentTokens.any { s -> s == t || (s.length >= 4 && t.length >= 4 && (s.contains(t) || t.contains(s))) }
            }
            val overlap = if (targetTokens.isEmpty()) 0.0 else matchedCount.toDouble() / targetTokens.size.toDouble()
            val isCorrect = student == target ||
                (target.length >= 2 && student.contains(target)) ||
                (targetTokens.size == 1 && matchedCount == 1) ||
                overlap >= 0.45

            val credit = when {
                isCorrect -> 1.0
                overlap >= 0.2 -> 0.5
                else -> 0.0
            }

            val explanation = when {
                isCorrect -> "Great answer! Your response matches the key concept in \"${note.title}\"."
                credit >= 0.5 -> "Partially right — you covered some key points, though your notes state: \"${q.correctAnswer}\"."
                else -> "Close effort! According to your notes, the key answer is \"${q.correctAnswer}\". ${q.explanation}"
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
        val sentences = splitSentences(cleanText(note.contentText))
        val qLower = userQuestion.lowercase()
        val qTokens = normalize(userQuestion).split(" ").filter { it.length >= 3 && it !in stopWords }.toSet()

        val fullReply = when {
            "summar" in qLower || "overview" in qLower -> {
                val bullets = note.keyFacts.take(4).joinToString("\n") { "• $it" }
                "Summary of \"${note.title}\":\n\n${note.summary}\n\nKey facts:\n$bullets"
            }
            "definition" in qLower || "define" in qLower || "terms" in qLower -> {
                if (note.concepts.isNotEmpty()) {
                    "Key definitions from \"${note.title}\":\n\n" +
                        note.concepts.take(5).joinToString("\n") { "• ${it.term}: ${it.definition}" }
                } else {
                    "Here are the most informative lines from \"${note.title}\":\n\n" +
                        sentences.take(4).joinToString("\n") { "• $it" }
                }
            }
            "memory" in qLower || "tip" in qLower || "remember" in qLower -> {
                val bullets = note.keyFacts.ifEmpty { sentences }.take(4)
                    .mapIndexed { i, f -> "${i + 1}. $f" }.joinToString("\n")
                "Memory anchors from \"${note.title}\":\n\n$bullets\n\nTip: Test yourself immediately using the Quiz tab!"
            }
            "quiz" in qLower || "test" in qLower -> {
                val fact = note.keyFacts.firstOrNull() ?: sentences.firstOrNull() ?: note.summary
                "Quick check from \"${note.title}\":\n\nIn your own words, explain:\n\"$fact\""
            }
            else -> {
                // Score every sentence in the actual uploaded note against the user's question
                val scored = sentences.map { s ->
                    val sTokens = normalize(s).split(" ").toSet()
                    val hits = qTokens.count { qt -> sTokens.any { st -> st == qt || (qt.length >= 4 && st.contains(qt)) } }
                    s to hits
                }.filter { it.second > 0 }.sortedByDescending { it.second }

                if (scored.isNotEmpty()) {
                    val topMatches = scored.take(3).joinToString("\n\n") { "• ${it.first}" }
                    "From your notes on \"${note.title}\":\n\n$topMatches"
                } else {
                    "I checked your notes on \"${note.title}\", and I couldn't find an exact match for that question. Here is what your notes DO cover:\n\n" +
                        "Topics: ${note.topics.joinToString(", ")}\n\nSummary: ${note.summary}"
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
        val sentences = splitSentences(cleanText(note.contentText))
        val topicTokens = normalize(topic).split(" ").filter { it.length >= 2 }.toSet()
        val relevant = sentences.filter { s ->
            val sn = normalize(s)
            topicTokens.any { it in sn }
        }.take(4).ifEmpty { note.keyFacts.take(3).ifEmpty { sentences.take(3) } }

        val concept = note.concepts.firstOrNull {
            it.term.contains(topic, ignoreCase = true) || topic.contains(it.term, ignoreCase = true)
        }
        val text = buildString {
            appendLine("1. Simple Meaning")
            appendLine(concept?.let { "${it.term}: ${it.definition}" } ?: relevant.firstOrNull() ?: note.summary)
            appendLine()
            appendLine("2. Relevant Points From Your Notes")
            relevant.forEach { appendLine("• $it") }
            appendLine()
            appendLine("3. Quick Memory Tip")
            append("Cover these notes and recall the main keyword for \"$topic\" out loud, then run a short quiz.")
        }
        return streamWordByWord(text, onChunk)
    }

    suspend fun generateSmartRevisionStream(
        note: StudyNote,
        weakTopics: List<String>,
        wrongItems: List<QuizEvaluationItem>,
        onChunk: (String) -> Unit
    ): String {
        val focusList = weakTopics.ifEmpty { note.topics.take(4) }.joinToString(", ")
        val facts = note.keyFacts.ifEmpty { splitSentences(note.contentText) }.take(5)
        val text = buildString {
            appendLine("Smart Revision Sheet — ${note.title}")
            appendLine("Focus Topics: $focusList")
            appendLine()
            if (wrongItems.isNotEmpty()) {
                appendLine("Missed Questions to Lock In:")
                wrongItems.take(6).forEach { item ->
                    appendLine("• [${item.question.topic}] Correct: ${item.question.correctAnswer}")
                    appendLine("  Excerpt: ${item.question.sourceReference}")
                }
                appendLine()
            }
            appendLine("Core Facts From Your File:")
            facts.forEach { appendLine("• $it") }
            appendLine()
            append("Next step: Tap \"Retry Weak Questions\" to verify mastery.")
        }
        return streamWordByWord(text, onChunk)
    }

    // --- Dynamic NLP Question Builder (works on ANY uploaded or pasted file) ---
    private fun generateDynamicPool(
        note: StudyNote,
        sentences: List<String>,
        definitions: List<ConceptDefinition>,
        keywords: List<String>
    ): List<QuizQuestion> {
        val pool = mutableListOf<QuizQuestion>()
        val topicPool = note.topics.ifEmpty { keywords.take(4).map { it.replaceFirstChar(Char::uppercaseChar) } }
            .ifEmpty { listOf(note.title) }
        val distractorBank = (definitions.map { it.term } + keywords.map { it.replaceFirstChar(Char::uppercaseChar) })
            .map { it.trim() }
            .filter { it.length >= 2 }
            .distinctBy { it.lowercase() }

        // 1. Definition-based MCQ, Short Answer & Fill Blank
        definitions.forEachIndexed { idx, def ->
            val topic = topicPool[idx % topicPool.size]
            val cleanTerm = def.term.trim()
            val defBody = extractDefinitionBody(def.definition, cleanTerm)

            // MCQ: Ask which term matches definition
            val distractors = pickDistractors(cleanTerm, distractorBank, count = 3)
            if (distractors.size == 3 && defBody.length >= 12) {
                val options = (listOf(cleanTerm) + distractors).shuffled(Random(idx + cleanTerm.hashCode()))
                pool.add(
                    QuizQuestion(
                        questionId = "def_mcq_$idx",
                        topic = topic,
                        difficulty = "Medium",
                        questionType = QuestionType.MCQ,
                        question = "According to your notes, which term matches: \"${defBody.take(125)}\"?",
                        options = options,
                        correctAnswer = cleanTerm,
                        explanation = def.definition,
                        sourceReference = def.definition
                    )
                )
            }

            // Fill in the blank: Mask term in sentence
            val blanked = replaceFirstWordIgnoreCase(def.definition, cleanTerm, "____")
            if (blanked != def.definition && blanked.length >= 20) {
                pool.add(
                    QuizQuestion(
                        questionId = "def_fb_$idx",
                        topic = topic,
                        difficulty = "Medium",
                        questionType = QuestionType.FILL_BLANK,
                        question = blanked,
                        options = emptyList(),
                        correctAnswer = cleanTerm,
                        explanation = def.definition,
                        sourceReference = def.definition
                    )
                )
            }

            // Short answer
            if (defBody.length >= 12) {
                pool.add(
                    QuizQuestion(
                        questionId = "def_sa_$idx",
                        topic = topic,
                        difficulty = "Hard",
                        questionType = QuestionType.SHORT_ANSWER,
                        question = "Based on your notes, briefly explain \"$cleanTerm\".",
                        options = emptyList(),
                        correctAnswer = defBody,
                        explanation = def.definition,
                        sourceReference = def.definition
                    )
                )
            }
        }

        // 2. Sentence-level Cloze MCQ, Fill Blank & True/False (True + False mutations!)
        sentences.filter { it.length in 32..220 }.take(24).forEachIndexed { idx, sentence ->
            val topic = topicPool[idx % topicPool.size]
            val keyTerm = pickKeyTermInSentence(sentence, keywords) ?: return@forEachIndexed
            val blanked = replaceFirstWordIgnoreCase(sentence, keyTerm, "____")

            if (blanked != sentence) {
                // Cloze MCQ with real distractors from the same document
                val distractors = pickDistractors(keyTerm, distractorBank, count = 3)
                if (distractors.size == 3) {
                    val options = (listOf(keyTerm) + distractors).shuffled(Random(idx * 31 + sentence.hashCode()))
                    pool.add(
                        QuizQuestion(
                            questionId = "cloze_mcq_$idx",
                            topic = topic,
                            difficulty = "Easy",
                            questionType = QuestionType.MCQ,
                            question = "Fill in the blank from your notes: $blanked",
                            options = options,
                            correctAnswer = keyTerm,
                            explanation = "Your notes state: \"$sentence\"",
                            sourceReference = sentence
                        )
                    )
                }

                // Fill blank
                pool.add(
                    QuizQuestion(
                        questionId = "cloze_fb_$idx",
                        topic = topic,
                        difficulty = "Medium",
                        questionType = QuestionType.FILL_BLANK,
                        question = blanked,
                        options = emptyList(),
                        correctAnswer = keyTerm,
                        explanation = sentence,
                        sourceReference = sentence
                    )
                )
            }

            // True / False: alternate between faithful TRUE and mutated FALSE statement
            val makeFalse = idx % 2 == 1
            val wrongSwap = if (makeFalse) pickDistractors(keyTerm, distractorBank, count = 1).firstOrNull() else null
            if (makeFalse && wrongSwap != null && blanked != sentence) {
                val falseSentence = replaceFirstWordIgnoreCase(sentence, keyTerm, wrongSwap)
                pool.add(
                    QuizQuestion(
                        questionId = "tf_f_$idx",
                        topic = topic,
                        difficulty = "Medium",
                        questionType = QuestionType.TRUE_FALSE,
                        question = "True or False: $falseSentence",
                        options = listOf("True", "False"),
                        correctAnswer = "False",
                        explanation = "False — your notes actually say \"$keyTerm\", not \"$wrongSwap\".",
                        sourceReference = sentence
                    )
                )
            } else {
                pool.add(
                    QuizQuestion(
                        questionId = "tf_t_$idx",
                        topic = topic,
                        difficulty = "Easy",
                        questionType = QuestionType.TRUE_FALSE,
                        question = "True or False: $sentence",
                        options = listOf("True", "False"),
                        correctAnswer = "True",
                        explanation = "True — this statement matches your uploaded study notes.",
                        sourceReference = sentence
                    )
                )
            }
        }

        return pool.distinctBy { normalize(it.question) }
    }

    private fun extractDefinitions(sentences: List<String>): List<ConceptDefinition> {
        val result = mutableListOf<ConceptDefinition>()
        val patterns = listOf(
            Regex("^([A-Za-z][A-Za-z0-9\\s\\-/()]{2,38})\\s+(?:is|are|refers to|means|represents|describes)\\s+(.{14,})$", RegexOption.IGNORE_CASE),
            Regex("^([A-Za-z][A-Za-z0-9\\s\\-/()]{2,36}):\\s+(.{14,})$")
        )
        for (s in sentences) {
            for (p in patterns) {
                val m = p.find(s.trim())
                if (m != null) {
                    val term = m.groupValues[1].trim()
                    val firstWord = term.split(" ").firstOrNull().orEmpty().lowercase()
                    if (firstWord !in setOf("this", "that", "it", "there", "here", "these", "those", "he", "she", "we", "they", "which", "when")) {
                        if (result.none { it.term.equals(term, ignoreCase = true) }) {
                            result.add(ConceptDefinition(term = term, definition = s.trim()))
                        }
                        break
                    }
                }
            }
        }
        return result
    }

    private fun extractTopKeywords(text: String, limit: Int): List<String> {
        val freq = mutableMapOf<String, Int>()
        val properCase = mutableMapOf<String, String>()
        Regex("\\b[A-Za-z0-9][A-Za-z0-9\\-]{2,}\\b").findAll(text).forEach { m ->
            val raw = m.value
            val low = raw.lowercase()
            if (low in stopWords || raw.length < 3 || raw.all { it.isDigit() && raw.length < 4 }) return@forEach
            val boost = when {
                raw.any { it.isDigit() } -> 3
                raw.all { it.isUpperCase() } && raw.length in 2..6 -> 3
                raw[0].isUpperCase() -> 2
                else -> 1
            }
            freq[low] = (freq[low] ?: 0) + boost
            if (!properCase.containsKey(low) || raw[0].isUpperCase()) {
                properCase[low] = raw
            }
        }
        return freq.entries
            .sortedByDescending { it.value }
            .take(limit)
            .map { properCase[it.key] ?: it.key }
    }

    private fun pickKeyTermInSentence(sentence: String, keywords: List<String>): String? {
        // Prefer numbers/years/acronyms, then frequent document keywords present in sentence
        val numMatch = Regex("\\b\\d{4}\\b|\\b\\d+(?:\\.\\d+)?%\\b").find(sentence)?.value
        if (numMatch != null) return numMatch

        for (kw in keywords) {
            if (Regex("\\b${Regex.escape(kw)}\\b", RegexOption.IGNORE_CASE).containsMatchIn(sentence)) {
                return Regex("\\b${Regex.escape(kw)}\\b", RegexOption.IGNORE_CASE).find(sentence)?.value ?: kw
            }
        }
        return Regex("\\b[A-Za-z]{6,}\\b").findAll(sentence)
            .map { it.value }
            .firstOrNull { it.lowercase() !in stopWords }
    }

    private fun pickDistractors(answer: String, bank: List<String>, count: Int): List<String> {
        val ansLow = answer.lowercase()
        val candidates = bank.filter {
            val l = it.lowercase()
            l != ansLow && !l.contains(ansLow) && !ansLow.contains(l) && l.length >= 2
        }.shuffled().take(count).toMutableList()

        // If the uploaded note is very short, supply neutral academic distractors
        val fallbacks = listOf("Unrelated factor", "Opposite process", "External assumption", "Secondary condition")
        var fIdx = 0
        while (candidates.size < count && fIdx < fallbacks.size) {
            val fb = fallbacks[fIdx++]
            if (fb.lowercase() != ansLow && candidates.none { it.equals(fb, ignoreCase = true) }) {
                candidates.add(fb)
            }
        }
        return candidates.take(count)
    }

    private fun extractDefinitionBody(fullSentence: String, term: String): String {
        val idx = fullSentence.indexOf(term, ignoreCase = true)
        if (idx >= 0) {
            val after = fullSentence.substring(idx + term.length)
                .trimStart(' ', ':', '-', '–')
                .replaceFirst(Regex("^(is|are|refers to|means|represents|describes)\\s+", RegexOption.IGNORE_CASE), "")
                .trim()
            if (after.length >= 10) return after
        }
        return fullSentence
    }

    private fun replaceFirstWordIgnoreCase(source: String, target: String, replacement: String): String {
        val pattern = Regex("\\b${Regex.escape(target)}\\b", RegexOption.IGNORE_CASE)
        return pattern.replaceFirst(source, replacement)
    }

    private fun cleanText(raw: String): String = raw
        .replace("\r\n", "\n")
        .replace(Regex("[\\t ]+"), " ")
        .replace(Regex("\n{3,}"), "\n\n")
        .trim()

    private fun splitSentences(text: String): List<String> = text
        .split(Regex("(?<=[.!?])\\s+|\\n+"))
        .map { it.trim().trimStart('•', '-', '*', ' ') }
        .filter { it.length >= 18 && it.count { ch -> ch.isLetter() } >= 10 }
        .distinct()

    private fun buildSummary(sentences: List<String>, keywords: List<String>): String {
        if (sentences.isEmpty()) return "Uploaded study material ready for review."
        val scored = sentences.map { s ->
            val low = s.lowercase()
            val score = keywords.take(10).count { it.lowercase() in low }
            s to score
        }.sortedByDescending { it.second }
        return scored.take(2).map { it.first }.joinToString(" ")
    }

    private fun selectKeyFacts(sentences: List<String>, keywords: List<String>, limit: Int): List<String> {
        return sentences.sortedByDescending { s ->
            val low = s.lowercase()
            keywords.take(12).count { it.lowercase() in low } +
                if (Regex("\\b\\d+\\b").containsMatchIn(s)) 2 else 0
        }.take(limit)
    }

    private fun inferTitle(sentences: List<String>, topics: List<String>): String {
        return topics.firstOrNull()?.let { "Study Notes: $it" }
            ?: sentences.firstOrNull()?.split(" ")?.take(4)?.joinToString(" ")
            ?: "Study Notes"
    }

    private suspend fun streamWordByWord(fullText: String, onChunk: (String) -> Unit): String {
        val words = fullText.split(" ")
        val buffer = StringBuilder()
        for (i in words.indices) {
            if (i > 0) buffer.append(' ')
            buffer.append(words[i])
            if (i % 4 == 0 || i == words.lastIndex) {
                onChunk(buffer.toString())
                delay(24L)
            }
        }
        return fullText
    }

    private fun normalize(value: String): String =
        value.trim().lowercase().replace(Regex("[^a-z0-9 ]"), "").replace(Regex("\\s+"), " ")
}
