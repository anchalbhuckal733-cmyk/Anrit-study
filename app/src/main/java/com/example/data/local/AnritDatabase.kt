package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        BookmarkEntity::class,
        PlannerTaskEntity::class,
        UserProgressEntity::class,
        MemoryNoteEntity::class,
        CachedNewsEntity::class,
        LocalFeedbackEntity::class,
        StudyCacheEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AnritDatabase : RoomDatabase() {
    abstract fun anritDao(): AnritDao

    companion object {
        @Volatile
        private var INSTANCE: AnritDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `study_cache` (`cacheKey` TEXT NOT NULL, `answerText` TEXT NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`cacheKey`))"
                )
            }
        }

        fun getInstance(context: Context): AnritDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AnritDatabase::class.java,
                    "anrit_study.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
        }
    }
}
