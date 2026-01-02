package com.premiumtodo.ink.brush

import kotlin.math.sqrt

/**
 * 铅笔笔刷实现
 * 
 * 特性：
 * - 石墨纹理模拟 (Requirements 4.1, 4.2)
 * - 倾斜阴影效果 (Requirements 4.3, 4.4)
 * - 多种硬度等级 (Requirement 4.5)
 * - 叠加加深效果 (Requirement 4.6)
 * 
 * Property 3: 对于任意压力值 p ∈ [0.0, 1.0]，计算的笔刷宽度应该相对于压力单调非递减
 * Property 4: 对于任意倾斜角度，当触控笔倾斜时，计算的笔刷宽度应该大于直立时的宽度
 */
data class PencilBrush(
    override val id: String,
    override val name: String,
    val hardness: PencilHardness = PencilHardness.HB,
    val textureIntensity: Float = 0.5f,
    val minWidth: Float = 0.5f,
    val maxWidth: Float = 6f
) : Brush {

    override val type: BrushType = BrushType.PENCIL

    /**
     * 计算铅笔笔触宽度
     * 
     * 实现逻辑：
     * 1. 基础宽度由压力决定 (满足 Property 3)
     * 2. 倾斜时产生宽阴影效果 (满足 Property 4, Requirements 4.3, 4.4)
     * 3. 软铅笔产生更宽的线条
     * 
     * @param pressure 压力值 [0.0, 1.0]
     * @param tiltX X轴倾斜 [-1.0, 1.0]
     * @param tiltY Y轴倾斜 [-1.0, 1.0]
     * @return 计算后的宽度
     */
    override fun calculateWidth(pressure: Float, tiltX: Float, tiltY: Float): Float {
        val clampedPressure = pressure.coerceIn(0f, 1f)
        
        // 计算倾斜程度
        val tiltMagnitude = calculateTiltMagnitude(tiltX, tiltY)
        
        // 软铅笔的宽度范围更大
        val softnessWidthBonus = hardness.softnessFactor * 2f
        val effectiveMaxWidth = maxWidth + softnessWidthBonus
        
        // 基础宽度：根据压力线性插值
        val baseWidth = minWidth + (effectiveMaxWidth - minWidth) * clampedPressure
        
        // 倾斜时产生宽阴影效果
        // 铅笔倾斜时宽度增加更明显（模拟侧锋阴影）
        // 最大增加 200% 的宽度（比钢笔更明显）
        val tiltWidthMultiplier = 1f + tiltMagnitude * 2f
        
        return baseWidth * tiltWidthMultiplier
    }

    /**
     * 计算铅笔透明度
     * 
     * 铅笔特性：
     * - 硬铅笔透明度较低（颜色较浅）
     * - 软铅笔透明度较高（颜色较深）
     * - 压力增加透明度
     * - 倾斜时透明度降低（模拟侧锋阴影效果）
     * 
     * @param pressure 压力值
     * @param velocity 速度值 (像素/秒)
     * @return 透明度 [0.2, 1.0]
     */
    override fun calculateOpacity(pressure: Float, velocity: Float): Float {
        val clampedPressure = pressure.coerceIn(0f, 1f)
        
        // 基础透明度由硬度决定
        val baseOpacity = hardness.baseOpacity
        
        // 压力增加透明度
        val pressureBonus = clampedPressure * (1f - baseOpacity) * 0.8f
        
        // 高速书写时透明度略降
        val velocityPenalty = if (velocity > 800f) {
            ((velocity - 800f) / 4000f).coerceAtMost(0.15f)
        } else {
            0f
        }
        
        return (baseOpacity + pressureBonus - velocityPenalty).coerceIn(0.2f, 1f)
    }

    /**
     * 计算倾斜时的透明度调整
     * 倾斜时透明度降低，模拟侧锋阴影效果
     * 
     * @param tiltX X轴倾斜
     * @param tiltY Y轴倾斜
     * @return 透明度调整因子 [0.3, 1.0]
     */
    fun calculateTiltOpacityFactor(tiltX: Float, tiltY: Float): Float {
        val tiltMagnitude = calculateTiltMagnitude(tiltX, tiltY)
        // 倾斜时透明度降低到 30%
        return 1f - tiltMagnitude * 0.7f
    }

    /**
     * 获取铅笔纹理
     * 返回石墨纹理，用于模拟铅笔在纸上的颗粒感
     */
    override fun getTexture(): BrushTexture {
        return BrushTexture(
            textureId = "graphite_${hardness.name.lowercase()}",
            width = 64,
            height = 64,
            data = null  // 实际纹理数据由渲染器加载
        )
    }

    /**
     * 计算倾斜程度
     * 
     * @param tiltX X轴倾斜 [-1.0, 1.0]
     * @param tiltY Y轴倾斜 [-1.0, 1.0]
     * @return 倾斜程度 [0.0, 1.0]
     */
    private fun calculateTiltMagnitude(tiltX: Float, tiltY: Float): Float {
        val clampedTiltX = tiltX.coerceIn(-1f, 1f)
        val clampedTiltY = tiltY.coerceIn(-1f, 1f)
        
        val magnitude = sqrt(clampedTiltX * clampedTiltX + clampedTiltY * clampedTiltY)
        return (magnitude / 1.414f).coerceIn(0f, 1f)
    }

    companion object {
        /**
         * 创建默认 HB 铅笔
         */
        fun default(): PencilBrush = PencilBrush(
            id = "pencil_hb",
            name = "HB 铅笔",
            hardness = PencilHardness.HB
        )

        /**
         * 创建 2H 硬铅笔（适合精细线条）
         */
        fun hard2H(): PencilBrush = PencilBrush(
            id = "pencil_2h",
            name = "2H 铅笔",
            hardness = PencilHardness.H2,
            minWidth = 0.3f,
            maxWidth = 3f
        )

        /**
         * 创建 2B 软铅笔（适合素描）
         */
        fun soft2B(): PencilBrush = PencilBrush(
            id = "pencil_2b",
            name = "2B 铅笔",
            hardness = PencilHardness.B2
        )

        /**
         * 创建 6B 超软铅笔（适合阴影）
         */
        fun soft6B(): PencilBrush = PencilBrush(
            id = "pencil_6b",
            name = "6B 铅笔",
            hardness = PencilHardness.B6,
            minWidth = 1f,
            maxWidth = 10f
        )
    }
}
