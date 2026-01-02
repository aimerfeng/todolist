package com.premiumtodo.presentation.haptic

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import javax.inject.Inject
import javax.inject.Singleton

/**
 * HapticEngine 的 Android 实现
 * 
 * 使用 VibrationEffect API 提供精确的触觉反馈模式。
 * 尊重系统触觉设置和辅助功能偏好。
 * 
 * Requirements: 18.1, 18.2, 18.3, 18.4, 18.5, 18.6
 */
@Singleton
class HapticEngineImpl @Inject constructor(
    private val context: Context
) : HapticEngine {
    
    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }
    
    /**
     * 播放机械点击反馈（创建 checkbox）
     * 
     * 使用 EFFECT_CLICK 提供清脆的机械点击感。
     * 
     * Requirements: 18.1, 18.6
     */
    override fun playMechanicalClick() {
        if (!isEnabled()) return
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(CLICK_DURATION_MS)
        }
    }
    
    /**
     * 播放完成任务反馈
     * 
     * 使用自定义波形提供令人满意的完成振动。
     * 波形设计：短-长-短，模拟"完成"的节奏感。
     * 
     * Requirements: 18.2, 18.6
     */
    override fun playTaskComplete() {
        if (!isEnabled()) return
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // 自定义波形：短振动 - 暂停 - 长振动
            // timings: [等待, 振动, 等待, 振动]
            val timings = longArrayOf(0, 30, 50, 80)
            val amplitudes = intArrayOf(0, 180, 0, 255)
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(COMPLETE_DURATION_MS)
        }
    }
    
    /**
     * 播放识别成功反馈
     * 
     * 使用 EFFECT_TICK 提供微妙的确认反馈。
     * 
     * Requirements: 18.3, 18.6
     */
    override fun playRecognitionSuccess() {
        if (!isEnabled()) return
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(TICK_DURATION_MS)
        }
    }
    
    /**
     * 播放轻微滴答反馈
     * 
     * 用于滑动阈值等场景的轻微反馈。
     */
    override fun playTick() {
        if (!isEnabled()) return
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(TICK_DURATION_MS)
        }
    }
    
    /**
     * 播放擦除反馈
     * 
     * 使用低强度振动模拟轻微摩擦感。
     * 
     * Requirements: 18.4, 18.6
     */
    override fun playEraseFriction() {
        if (!isEnabled()) return
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // 低强度短振动，模拟摩擦感
            vibrator.vibrate(VibrationEffect.createOneShot(FRICTION_DURATION_MS, FRICTION_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(FRICTION_DURATION_MS)
        }
    }
    
    /**
     * 播放警告反馈
     * 
     * 使用 EFFECT_HEAVY_CLICK 或自定义强振动提供警告。
     */
    override fun playWarning() {
        if (!isEnabled()) return
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(WARNING_DURATION_MS)
        }
    }
    
    /**
     * 检查触觉反馈是否启用
     * 
     * 检查以下条件：
     * 1. 设备是否有振动器
     * 2. 系统触觉反馈设置是否启用
     * 
     * Requirements: 18.5
     */
    override fun isEnabled(): Boolean {
        // 检查设备是否支持振动
        if (!vibrator.hasVibrator()) {
            return false
        }
        
        // 检查系统触觉反馈设置
        return try {
            val hapticFeedbackEnabled = Settings.System.getInt(
                context.contentResolver,
                Settings.System.HAPTIC_FEEDBACK_ENABLED,
                1 // 默认启用
            )
            hapticFeedbackEnabled == 1
        } catch (e: Exception) {
            // 如果无法读取设置，默认启用
            true
        }
    }
    
    companion object {
        // 振动时长常量（毫秒）
        private const val CLICK_DURATION_MS = 10L
        private const val COMPLETE_DURATION_MS = 100L
        private const val TICK_DURATION_MS = 5L
        private const val FRICTION_DURATION_MS = 15L
        private const val WARNING_DURATION_MS = 50L
        
        // 振动强度常量 (0-255)
        private const val FRICTION_AMPLITUDE = 80
    }
}
