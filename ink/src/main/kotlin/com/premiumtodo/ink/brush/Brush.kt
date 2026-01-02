package com.premiumtodo.ink.brush

/**
 * 笔刷接口
 * 定义所有笔刷类型必须实现的基本功能
 * 
 * Requirements: 2.1, 2.2
 */
interface Brush {
    val id: String
    val name: String
    val type: BrushType

    /**
     * 根据输入参数计算笔触宽度
     * 
     * @param pressure 压力值 [0.0, 1.0]
     * @param tiltX X轴倾斜角度 [-1.0, 1.0]
     * @param tiltY Y轴倾斜角度 [-1.0, 1.0]
     * @return 计算后的笔触宽度
     * 
     * Property 3: 对于任意压力值 p ∈ [0.0, 1.0]，计算的笔刷宽度应该相对于压力单调非递减
     * Property 4: 对于任意倾斜角度，当触控笔倾斜时，计算的笔刷宽度应该大于直立时的宽度
     */
    fun calculateWidth(pressure: Float, tiltX: Float, tiltY: Float): Float

    /**
     * 根据输入参数计算笔触透明度
     * 
     * @param pressure 压力值 [0.0, 1.0]
     * @param velocity 速度值 (像素/秒)
     * @return 计算后的透明度 [0.0, 1.0]
     */
    fun calculateOpacity(pressure: Float, velocity: Float): Float

    /**
     * 获取笔刷纹理
     * 
     * @return 笔刷纹理对象
     */
    fun getTexture(): BrushTexture
}
