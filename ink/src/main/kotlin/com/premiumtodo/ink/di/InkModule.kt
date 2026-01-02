package com.premiumtodo.ink.di

import com.premiumtodo.ink.predictor.KalmanStrokePredictor
import com.premiumtodo.ink.predictor.StrokePredictor
import com.premiumtodo.ink.recognizer.ShapeRecognizer
import com.premiumtodo.ink.recognizer.ShapeRecognizerImpl
import com.premiumtodo.ink.renderer.InkRenderer
import com.premiumtodo.ink.renderer.OpenGLInkRenderer
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class InkModule {
    
    @Binds
    @Singleton
    abstract fun bindStrokePredictor(
        kalmanStrokePredictor: KalmanStrokePredictor
    ): StrokePredictor
    
    @Binds
    @Singleton
    abstract fun bindShapeRecognizer(
        shapeRecognizerImpl: ShapeRecognizerImpl
    ): ShapeRecognizer
    
    companion object {
        @Provides
        @Singleton
        fun provideInkRenderer(): InkRenderer {
            return OpenGLInkRenderer()
        }
    }
}
