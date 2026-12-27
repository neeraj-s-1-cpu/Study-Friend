package com.example.data.local

import com.example.model.ConceptDefinition
import com.example.model.QuestionType
import com.example.model.QuizAttempt
import com.example.model.QuizEvaluationItem
import com.example.model.QuizQuestion
import com.example.model.StudyNote
import com.example.model.TopicStat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class StudyRepository(private val dao: StudyDao) {

    val notes: Flow<List<StudyNote>> = dao.observeNotes().map { list ->
        list.map { it.toDomain() }
    }

    val attempts: Flow<List<QuizAttempt>> = dao.observeAttempts().map { list ->
        list.map { it.toDomain() }
    }

    val topicStats: Flow<List<TopicStat>> = dao.observeTopicStats().map { list ->
        list.map { TopicStat(it.topic, it.attempted, it.correct, it.lastPracticedAt) }
    }

    suspend fun getNoteById(id: Long): StudyNote? = dao.getNoteById(id)?.toDomain()

    suspend fun saveNote(note: StudyNote): Long = dao.insertNote(note.toEntity())

    suspend fun deleteNote(id: Long) = dao.deleteNoteById(id)

    suspend fun getAttemptById(id: Long): QuizAttempt? = dao.getAttemptById(id)?.toDomain()

    suspend fun saveQuizAttempt(attempt: QuizAttempt): Long {
        val insertedId = dao.insertAttempt(attempt.toEntity())
        val now = System.currentTimeMillis()
        // Update per-topic cumulative stats strictly from real graded results
        val groupedByTopic = attempt.results.groupBy { it.question.topic.ifBlank { "General" } }
        for ((topic, items) in groupedByTopic) {
            val existing = dao.getTopicStat(topic)
            val newAttempted = (existing?.attempted ?: 0) + items.size
            val newCorrect = (existing?.correct ?: 0) + items.count { it.isCorrect }
            dao.upsertTopicStat(
                TopicStatEntity(
                    topic = topic,
                    attempted = newAttempted,
                    correct = newCorrect,
                    lastPracticedAt = now
                )
            )
        }
        return insertedId
    }

    private fun StudyNoteEntity.toDomain(): StudyNote {
        val topics = parseStringArray(topicsJson)
        val facts = parseStringArray(keyFactsJson)
        val concepts = try {
            val arr = JSONArray(conceptsJson)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val term = obj.optString("term").trim()
                val def = obj.optString("definition").trim()
                if (term.isNotEmpty()) ConceptDefinition(term, def) else null
            }
        } catch (_: Exception) {
            emptyList()
        }
        return StudyNote(
            id = id,
            title = title,
            fileName = fileName,
            fileType = fileType,
            contentText = contentText,
            summary = summary,
            topics = topics,
            concepts = concepts,
            keyFacts = facts,
            createdAt = createdAt
        )
    }

    private fun StudyNote.toEntity(): StudyNoteEntity {
        val topicsArr = JSONArray().apply { topics.forEach { put(it) } }
        val factsArr = JSONArray().apply { keyFacts.forEach { put(it) } }
        val conceptsArr = JSONArray().apply {
            concepts.forEach {
                put(JSONObject().apply {
                    put("term", it.term)
                    put("definition", it.definition)
                })
            }
        }
        return StudyNoteEntity(
            id = id,
            title = title,
            fileName = fileName,
            fileType = fileType,
            contentText = contentText,
            summary = summary,
            topicsJson = topicsArr.toString(),
            conceptsJson = conceptsArr.toString(),
            keyFactsJson = factsArr.toString(),
            createdAt = createdAt
        )
    }

    private fun QuizAttemptEntity.toDomain(): QuizAttempt {
        val results = try {
            val arr = JSONArray(resultsJson)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val optionsArr = obj.optJSONArray("options")
                val options = if (optionsArr != null) {
                    (0 until optionsArr.length()).map { optionsArr.optString(it) }
                } else emptyList()
                val q = QuizQuestion(
                    questionId = obj.optString("questionId", "q_${idx + 1}"),
                    topic = obj.optString("topic", "General"),
                    difficulty = obj.optString("difficulty", "Medium"),
                    questionType = QuestionType.fromApi(obj.optString("questionType", "MCQ")),
                    question = obj.optString("question"),
                    options = options,
                    correctAnswer = obj.optString("correctAnswer"),
                    explanation = obj.optString("explanation"),
                    sourceReference = obj.optString("sourceReference")
                )
                QuizEvaluationItem(
                    question = q,
                    userAnswer = obj.optString("userAnswer"),
                    isCorrect = obj.optBoolean("isCorrect", false),
                    mistakeExplanation = obj.optString("mistakeExplanation"),
                    scoreCredit = obj.optDouble("scoreCredit", if (obj.optBoolean("isCorrect", false)) 1.0 else 0.0)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
        return QuizAttempt(
            id = id,
            noteId = noteId,
            noteTitle = noteTitle,
            difficulty = difficulty,
            totalQuestions = totalQuestions,
            correctCount = correctCount,
            wrongCount = wrongCount,
            accuracyPercent = accuracyPercent,
            durationSeconds = durationSeconds,
            results = results,
            completedAt = completedAt
        )
    }

    private fun QuizAttempt.toEntity(): QuizAttemptEntity {
        val arr = JSONArray().apply {
            results.forEach { item ->
                put(JSONObject().apply {
                    put("questionId", item.question.questionId)
                    put("topic", item.question.topic)
                    put("difficulty", item.question.difficulty)
                    put("questionType", item.question.questionType.apiValue)
                    put("question", item.question.question)
                    put("options", JSONArray().apply { item.question.options.forEach { put(it) } })
                    put("correctAnswer", item.question.correctAnswer)
                    put("explanation", item.question.explanation)
                    put("sourceReference", item.question.sourceReference)
                    put("userAnswer", item.userAnswer)
                    put("isCorrect", item.isCorrect)
                    put("mistakeExplanation", item.mistakeExplanation)
                    put("scoreCredit", item.scoreCredit)
                })
            }
        }
        return QuizAttemptEntity(
            id = id,
            noteId = noteId,
            noteTitle = noteTitle,
            difficulty = difficulty,
            totalQuestions = totalQuestions,
            correctCount = correctCount,
            wrongCount = wrongCount,
            accuracyPercent = accuracyPercent,
            durationSeconds = durationSeconds,
            resultsJson = arr.toString(),
            completedAt = completedAt
        )
    }

    private fun parseStringArray(json: String): List<String> = try {
        val arr = JSONArray(json)
        (0 until arr.length()).mapNotNull { arr.optString(it).trim().takeIf(String::isNotEmpty) }
    } catch (_: Exception) {
        emptyList()
    }
}
