package com.premiumtodo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.premiumtodo.data.local.converter.Converters
import com.premiumtodo.data.local.dao.NotebookDao
import com.premiumtodo.data.local.dao.OcrDao
import com.premiumtodo.data.local.dao.PageDao
import com.premiumtodo.data.local.dao.StrokeDao
import com.premiumtodo.data.local.dao.TaskDao
import com.premiumtodo.data.local.entity.NotebookEntity
import com.premiumtodo.data.local.entity.OcrContentEntity
import com.premiumtodo.data.local.entity.OcrIndexEntity
import com.premiumtodo.data.local.entity.PageEntity
import com.premiumtodo.data.local.entity.RecognitionSettingsEntity
import com.premiumtodo.data.local.entity.StrokeEntity
import com.premiumtodo.data.local.entity.TaskEntity

/**
 * Room database for Premium Todo App.
 * 
 * Contains tables for:
 * - Notebooks: User's notebooks with custom covers
 * - Pages: Individual pages within notebooks
 * - Strokes: Handwritten strokes with binary point data
 * - Tasks: Tasks created from handwriting recognition
 * - RecognitionSettings: Symbol recognition configuration
 * - OcrContent: OCR recognized text with spatial data
 * - OcrIndex: FTS4 index for full-text search
 */
@Database(
    entities = [
        NotebookEntity::class,
        PageEntity::class,
        StrokeEntity::class,
        TaskEntity::class,
        RecognitionSettingsEntity::class,
        OcrContentEntity::class,
        OcrIndexEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun notebookDao(): NotebookDao
    abstract fun pageDao(): PageDao
    abstract fun strokeDao(): StrokeDao
    abstract fun taskDao(): TaskDao
    abstract fun ocrDao(): OcrDao

    companion object {
        private const val DATABASE_NAME = "premium_todo_db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}
