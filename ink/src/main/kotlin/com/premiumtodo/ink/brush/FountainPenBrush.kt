package com.premiumtodo.ink.brush

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * 钢笔笔刷实现
 * 
 * 特性：
 * - 压力敏感宽度变化 (Requirements 3.1, 3.2, 3.3)
 * - 倾斜角度效果 (Requirement 3.5)
 * - 墨水流动模拟
 * 
 * Property 3: 对于任意压力值 p ∈ [0.0, 1.0]，计算的笔刷宽度应该相对于压力单调非递减
 * Property 4: 对于任意倾斜角度，当触控笔倾斜时，计算的笔刷宽度应该大于直立时的宽度
 */
data class FountainPenBrush(
    override val id: String,
    override val name: String,
    val minWidth: Float = 1f,
    val maxWidth: Float = 8f,
    val inkColor: Int = 0xFF000000.toInt(),
    val inkSpreadFactor: Float = 0.1f
) : Brush {

    override val type: BrushType = BrushType.FOUNTAIN_PEN

    /**
     * 计算钢笔笔触宽度
     * 
     * 实现逻辑：
     * 1. 基础宽度由压力决定，压力越大宽度越大 (满足 Property 3)
     * 2. 倾斜角度增加额外宽度，模拟书法效果 (满足 Property 4)
     * 
     * @param pressure 压力值 [0.0, 1.0]，轻压产生细线，重压产生粗线
     * @param tiltX X轴倾斜 [-1.0, 1.0]
     * @param tiltY Y轴倾斜 [-1.0, 1.0]
     * @return 计算后的宽度，范围 [minWidth, maxWidth * (1 + tiltFactor)]
     */
    override fun calculateWidth(pressure: Float, tiltX: Float, tiltY: Float): Float {
        // 确保压力值在有效范围内
        val clampedPressure = pressure.coerceIn(0f, 1f)
        
        // 基础宽度：根据压力线性插值
        // 压力 0.0 -> minWidth, 压力 1.0 -> maxWidth
        val baseWidth = minWidth + (maxWidth - minWidth) * clampedPressure
        
        // 计算倾斜程度 (0.0 = 直立, 1.0 = 完全倾斜)
        val tiltMagnitude = calculateTiltMagnitude(tiltX, tiltY)
        
        // 倾斜增加宽度，模拟钢笔书法效果
        // 最大增加 50% 的宽度
        val tiltWidthBonus = baseWidth * tiltMagnitude * 0.5f
        
        return baseWidth + tiltWidthBonus
    }

    /**
     * 计算钢笔透明度
     * 
     * 钢笔墨水通常是不透明的，但速度会略微影响墨水浓度
     * 
     * @param pressure 压力值
     * @param velocity 速度值 (像素/秒)
     * @return 透明度 [0.8, 1.0]
     */
    override fun calculateOpacity(pressure: Float, velocity: Float): Float {
        val clampedPressure = pressure.coerceIn(0f, 1f)
        
        // 基础透明度较高
        val baseOpacity = 0.9f
        
        // 压力增加透明度
        val pressureBonus = clampedPressure * 0.1f
        
        // 高速书写时墨水略淡
        val velocityPenalty = if (velocity > 1000f) {
            ((velocity - 1000f) / 5000f).coerceAtMost(0.1f)
        } else {
            0f
        }
        
        return (baseOpacity + pressureBonus - velocityPenalty).coerceIn(0.8f, 1f)
    }

    /**
     * 获取钢笔纹理
     * 钢笔使用平滑纹理，无特殊纹理效果
     */
    override fun getTexture(): BrushTexture = BrushTexture.NONE

    /**
     * 计算倾斜程度
     * 
     * @param tiltX X轴倾斜 [-1.0, 1.0]
     * @param tiltY Y轴倾斜 [-1.0, 1.0]
     * @return 倾斜程度 [0.0, 1.0]，0表示直立，1表示完全倾斜
     */
    private fun calculateTiltMagnitude(tiltX: Float, tiltY: Float): Float {
        val clampedTiltX = tiltX.coerceIn(-1f, 1f)
        val clampedTiltY = tiltY.coerceIn(-1f, 1f)
        
        // 使用欧几里得距离计算倾斜程度
        val magnitude = sqrt(clampedTiltX * clampedTiltX + clampedTiltY * clampedTiltY)
        
        // 归一化到 [0, 1] 范围 (最大倾斜为 sqrt(2) ≈ 1.414)
        return (magnitude / 1.414f).coerceIn(0f, 1f)
    }

    companion object {
        /**
         * 创建默认钢笔
         */
        fun default(): FountainPenBrush = FountainPenBrush(
            id = "fountain_pen_default",
            name = "钢笔"
        )

        /**
         * 创建细钢笔
         */
        fun fine(): FountainPenBrush = FountainPenBrush(
            id = "fountain_pen_fine",
            name = "细钢笔",
            minWidth = 0.5f,
            maxWidth = 4f
        )

        /**
         * 创建粗钢笔
         */
        fun bold(): FountainPenBrush = FountainPenBrush(
            id = "fountain_pen_bold",
            name = "粗钢笔",
            minWidth = 2f,
            maxWidth = 12f
        )
    }
}
