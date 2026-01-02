package com.premiumtodo.vision.di

import com.premiumtodo.vision.ocr.OcrEngine
import com.premiumtodo.vision.ocr.OcrEngineImpl
import com.premiumtodo.vision.search.SearchIndexer
import com.premiumtodo.vision.search.SearchIndexerImpl
import com.premiumtodo.vision.thumbnail.ThumbnailGenerator
import com.premiumtodo.vision.thumbnail.ThumbnailGeneratorImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for Vision layer dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class VisionModule {

    @Binds
    @Singleton
    abstract fun bindOcrEngine(impl: OcrEngineImpl): OcrEngine

    @Binds
    @Singleton
    abstract fun bindSearchIndexer(impl: SearchIndexerImpl): SearchIndexer

    @Binds
    @Singleton
    abstract fun bindThumbnailGenerator(impl: ThumbnailGeneratorImpl): ThumbnailGenerator
}
