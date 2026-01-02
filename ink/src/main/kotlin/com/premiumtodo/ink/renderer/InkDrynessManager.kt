package com.premiumtodo.ink.renderer

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * 墨水干燥状态管理器
 * 
 * 管理笔画从湿墨水到干墨水的过渡动画
 * 
 * Requirements: 2.5, 2.6
 * - 新笔画显示湿墨水高光效果
 * - 2秒后过渡到干墨水状态
 */
class InkDrynessManager(
    private val renderer: InkRenderer,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) {
    
    /**
     * 干燥动画持续时间 (毫秒)
     */
    companion object {
        const val DRY_DURATION_MS = 2000L
        const val UPDATE_INTERVAL_MS = 16L // ~60fps
        const val TOLERANCE_MS = 100L
    }
    
    // 追踪每个笔画的干燥任务
    private val dryingJobs = ConcurrentHashMap<String, Job>()
    
    // 追踪笔画创建时间
    private val strokeCreationTimes = ConcurrentHashMap<String, Long>()
    
    /**
     * 开始笔画的干燥动画
     * 
     * @param strokeId 笔画ID
     */
    fun startDrying(strokeId: String) {
        // 取消之前的任务（如果有）
        dryingJobs[strokeId]?.cancel()
        
        val startTime = System.currentTimeMillis()
        strokeCreationTimes[strokeId] = startTime
        
        // 初始状态：完全湿润
        renderer.updateInkDryness(strokeId, 0f)
        
        // 启动干燥动画
        val job = scope.launch {
            var elapsed = 0L
            
            while (elapsed < DRY_DURATION_MS) {
                delay(UPDATE_INTERVAL_MS)
                elapsed = System.currentTimeMillis() - startTime
                
                // 计算干燥进度 (0.0 -> 1.0)
                val progress = (elapsed.toFloat() / DRY_DURATION_MS).coerceIn(0f, 1f)
                
                // 使用缓动函数使过渡更自然
                val easedProgress = easeOutQuad(progress)
                
                renderer.updateInkDryness(strokeId, easedProgress)
            }
            
            // 确保最终状态是完全干燥
            renderer.updateInkDryness(strokeId, 1f)
            
            // 清理
            dryingJobs.remove(strokeId)
        }
        
        dryingJobs[strokeId] = job
    }
    
    /**
     * 取消笔画的干燥动画
     * 
     * @param strokeId 笔画ID
     */
    fun cancelDrying(strokeId: String) {
        dryingJobs[strokeId]?.cancel()
        dryingJobs.remove(strokeId)
        strokeCreationTimes.remove(strokeId)
    }
    
    /**
     * 获取笔画的预期干燥状态
     * 基于创建时间计算
     * 
     * @param strokeId 笔画ID
     * @return 干燥程度 0.0-1.0
     */
    fun getExpectedDryness(strokeId: String): Float {
        val creationTime = strokeCreationTimes[strokeId] ?: return 1f
        val elapsed = System.currentTimeMillis() - creationTime
        
        return if (elapsed >= DRY_DURATION_MS) {
            1f
        } else {
            (elapsed.toFloat() / DRY_DURATION_MS).coerceIn(0f, 1f)
        }
    }
    
    /**
     * 检查笔画是否已完全干燥
     * 
     * @param strokeId 笔画ID
     * @return true 如果已干燥或不存在
     */
    fun isDry(strokeId: String): Boolean {
        return renderer.getInkDryness(strokeId) >= 1f
    }
    
    /**
     * 检查笔画是否在干燥过程中
     * 
     * @param strokeId 笔画ID
     * @return true 如果正在干燥
     */
    fun isDrying(strokeId: String): Boolean {
        return dryingJobs.containsKey(strokeId)
    }
    
    /**
     * 立即将笔画设置为干燥状态
     * 
     * @param strokeId 笔画ID
     */
    fun setDry(strokeId: String) {
        cancelDrying(strokeId)
        renderer.updateInkDryness(strokeId, 1f)
    }
    
    /**
     * 清理所有干燥任务
     */
    fun release() {
        dryingJobs.values.forEach { it.cancel() }
        dryingJobs.clear()
        strokeCreationTimes.clear()
    }
    
    /**
     * 缓出二次方缓动函数
     * 使干燥过渡更自然
     */
    private fun easeOutQuad(t: Float): Float {
        return 1f - (1f - t) * (1f - t)
    }
}
