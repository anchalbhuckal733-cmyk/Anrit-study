package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val type: String, // AI_ANSWER, NEWS, EXAM_NOTE, YOUTUBE, MEMORY_NOTE
    val title: String,
    val subtitle: String,
    val content: String,
    val sourceUrl: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "planner_tasks")
data class PlannerTaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String,
    val examTag: String,
    val targetMinutes: Int,
    val done: Boolean = false,
    val scheduledDate: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 0,
    val streakDays: Int = 1,
    val questionsSolved: Int = 0,
    val correctAnswers: Int = 0,
    val mockTestsCompleted: Int = 0,
    val lastActiveDate: String = ""
)

@Entity(tableName = "memory_notes")
data class MemoryNoteEntity(
    @PrimaryKey val id: String,
    val topic: String,
    val language: String,
    val mnemonics: String,
    val flashcardsJson: String,
    val mindMap: String,
    val revisionTable: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_news")
data class CachedNewsEntity(
    @PrimaryKey val id: String,
    val category: String,
    val language: String,
    val title: String,
    val sourceName: String,
    val sourceUrl: String,
    val pubDateFormatted: String,
    val pubTimeFormatted: String,
    val publishedEpoch: Long,
    val breaking: Boolean,
    val summary: String = ""
)

@Entity(tableName = "local_feedback")
data class LocalFeedbackEntity(
    @PrimaryKey val id: String,
    val category: String,
    val message: String,
    val status: String = "saved_locally",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_cache")
data class StudyCacheEntity(
    @PrimaryKey val cacheKey: String,
    val answerText: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)
