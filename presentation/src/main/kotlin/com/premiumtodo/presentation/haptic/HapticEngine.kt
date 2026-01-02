package com.premiumtodo.presentation.haptic

/**
 * 触觉反馈引擎接口
 * 
 * 提供各种触觉反馈模式，用于增强用户交互体验。
 * 实现必须尊重系统触觉设置和辅助功能偏好。
 * 
 * Requirements: 18.1, 18.2, 18.3, 18.4, 18.5, 18.6
 */
interface HapticEngine {
    /**
     * 播放机械点击反馈（创建 checkbox）
     * 
     * 当用户手绘 checkbox 被识别并转换为 UI checkbox 时调用。
     * 提供类似机械开关的清脆点击感。
     * 
     * Requirements: 18.1
     */
    fun playMechanicalClick()
    
    /**
     * 播放完成任务反馈
     * 
     * 当用户通过划线完成任务时调用。
     * 提供令人满意的完成振动反馈。
     * 
     * Requirements: 18.2
     */
    fun playTaskComplete()
    
    /**
     * 播放识别成功反馈
     * 
     * 当形状识别成功时调用。
     * 提供微妙的确认滴答反馈。
     * 
     * Requirements: 18.3
     */
    fun playRecognitionSuccess()
    
    /**
     * 播放轻微滴答反馈（滑动阈值）
     * 
     * 用于滑动操作达到阈值时的反馈。
     */
    fun playTick()
    
    /**
     * 播放擦除反馈
     * 
     * 当用户擦除内容时调用。
     * 提供轻微的摩擦感反馈。
     * 
     * Requirements: 18.4
     */
    fun playEraseFriction()
    
    /**
     * 播放警告反馈（删除操作）
     * 
     * 用于删除等破坏性操作的警告反馈。
     */
    fun playWarning()
    
    /**
     * 检查触觉反馈是否启用
     * 
     * 检查系统触觉设置和辅助功能偏好。
     * 
     * Requirements: 18.5
     * 
     * @return true 如果触觉反馈已启用且可用
     */
    fun isEnabled(): Boolean
}
