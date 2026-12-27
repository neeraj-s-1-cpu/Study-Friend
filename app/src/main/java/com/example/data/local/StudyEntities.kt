package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val fileName: String,
    val fileType: String,
    val contentText: String,
    val summary: String,
    val topicsJson: String,
    val conceptsJson: String,
    val keyFactsJson: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val noteId: Long,
    val noteTitle: String,
    val difficulty: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val accuracyPercent: Int,
    val durationSeconds: Int,
    val resultsJson: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "topic_stats")
data class TopicStatEntity(
    @PrimaryKey val topic: String,
    val attempted: Int,
    val correct: Int,
    val lastPracticedAt: Long
)
