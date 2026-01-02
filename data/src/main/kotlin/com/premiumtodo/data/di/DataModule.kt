package com.premiumtodo.data.di

import android.content.Context
import com.premiumtodo.data.export.PageExporter
import com.premiumtodo.data.export.PageExporterImpl
import com.premiumtodo.data.local.AppDatabase
import com.premiumtodo.data.local.dao.NotebookDao
import com.premiumtodo.data.local.dao.OcrDao
import com.premiumtodo.data.local.dao.PageDao
import com.premiumtodo.data.local.dao.StrokeDao
import com.premiumtodo.data.local.dao.TaskDao
import com.premiumtodo.data.repository.NotebookRepositoryImpl
import com.premiumtodo.data.repository.StrokeRepositoryImpl
import com.premiumtodo.data.repository.TaskRepositoryImpl
import com.premiumtodo.domain.repository.NotebookRepository
import com.premiumtodo.domain.repository.StrokeRepository
import com.premiumtodo.domain.repository.TaskRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module providing data layer dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideNotebookDao(database: AppDatabase): NotebookDao {
        return database.notebookDao()
    }

    @Provides
    @Singleton
    fun providePageDao(database: AppDatabase): PageDao {
        return database.pageDao()
    }

    @Provides
    @Singleton
    fun provideStrokeDao(database: AppDatabase): StrokeDao {
        return database.strokeDao()
    }

    @Provides
    @Singleton
    fun provideTaskDao(database: AppDatabase): TaskDao {
        return database.taskDao()
    }

    @Provides
    @Singleton
    fun provideOcrDao(database: AppDatabase): OcrDao {
        return database.ocrDao()
    }
}

/**
 * Hilt module for binding repository interfaces to implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindStrokeRepository(impl: StrokeRepositoryImpl): StrokeRepository

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindNotebookRepository(impl: NotebookRepositoryImpl): NotebookRepository

    @Binds
    @Singleton
    abstract fun bindPageExporter(impl: PageExporterImpl): PageExporter
}
