package com.premiumtodo.presentation.di

import android.content.Context
import com.premiumtodo.presentation.haptic.HapticEngine
import com.premiumtodo.presentation.haptic.HapticEngineImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt 模块，提供 Presentation 层的依赖
 */
@Module
@InstallIn(SingletonComponent::class)
object PresentationModule {
    
    /**
     * 提供 HapticEngine 实例
     * 
     * Requirements: 18.1, 18.2, 18.3, 18.4, 18.5, 18.6
     */
    @Provides
    @Singleton
    fun provideHapticEngine(
        @ApplicationContext context: Context
    ): HapticEngine {
        return HapticEngineImpl(context)
    }
}
