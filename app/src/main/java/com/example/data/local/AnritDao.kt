package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AnritDao {
    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAtMillis DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: String)

    // Planner
    @Query("SELECT * FROM planner_tasks ORDER BY done ASC, createdAtMillis DESC")
    fun observePlannerTasks(): Flow<List<PlannerTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlannerTask(task: PlannerTaskEntity)

    @Query("UPDATE planner_tasks SET done = :done WHERE id = :id")
    suspend fun updatePlannerDone(id: String, done: Boolean)

    @Query("DELETE FROM planner_tasks WHERE id = :id")
    suspend fun deletePlannerTask(id: String)

    // User Progress
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun observeProgress(): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1")
    suspend fun getProgressOnce(): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: UserProgressEntity)

    // Memory Notes
    @Query("SELECT * FROM memory_notes ORDER BY createdAtMillis DESC")
    fun observeMemoryNotes(): Flow<List<MemoryNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemoryNote(note: MemoryNoteEntity)

    @Query("DELETE FROM memory_notes WHERE id = :id")
    suspend fun deleteMemoryNote(id: String)

    // Cached News
    @Query("SELECT * FROM cached_news WHERE category = :category AND language = :language ORDER BY publishedEpoch DESC")
    fun observeCachedNews(category: String, language: String): Flow<List<CachedNewsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewsBatch(items: List<CachedNewsEntity>)

    @Query("DELETE FROM cached_news WHERE category = :category AND language = :language")
    suspend fun clearNewsForCategory(category: String, language: String)

    // Local Feedback
    @Query("SELECT * FROM local_feedback ORDER BY createdAtMillis DESC")
    fun observeLocalFeedback(): Flow<List<LocalFeedbackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocalFeedback(feedback: LocalFeedbackEntity)

    // Study Answer Cache (zero-quota instant repeat lookup)
    @Query("SELECT * FROM study_cache WHERE cacheKey = :key LIMIT 1")
    suspend fun getCachedStudyAnswer(key: String): StudyCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedStudyAnswer(entry: StudyCacheEntity)
}
