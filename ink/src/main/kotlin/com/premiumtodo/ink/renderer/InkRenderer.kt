package com.premiumtodo.ink.renderer

import android.graphics.TextureView
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.Viewport
import com.premiumtodo.ink.brush.Brush
import com.premiumtodo.ink.predictor.PredictedPoint

/**
 * 墨水渲染器接口
 * 
 * 重要实现说明：
 * - 必须使用 TextureView (而非 SurfaceView) 以避免 Z-ordering 问题
 * - 通过 AndroidView Composable 包裹 TextureView 集成到 Compose
 * - 确保 Compose UI (悬浮工具栏、Dialog) 始终浮在 OpenGL 画布之上
 * - Android 11+ 可选使用 SurfaceControl 精确控制层级
 * 
 * Requirements: 1.2, 1.3
 */
interface InkRenderer {
    /**
     * 初始化 OpenGL 上下文
     * @param textureView 必须使用 TextureView 而非 SurfaceView
     */
    fun initialize(textureView: TextureView)

    /**
     * 渲染笔触点序列
     * @param points 要渲染的点
     * @param brush 使用的笔刷
     */
    fun renderStroke(points: List<PredictedPoint>, brush: Brush)

    /**
     * 渲染完整的画布内容
     * @param strokes 所有笔画
     * @param viewport 当前视口
     */
    fun renderCanvas(strokes: List<Stroke>, viewport: Viewport)

    /**
     * 更新墨水干燥状态
     * @param strokeId 笔画ID
     * @param dryness 干燥程度 0.0-1.0
     */
    fun updateInkDryness(strokeId: String, dryness: Float)

    /**
     * 获取笔画的当前干燥状态
     * @param strokeId 笔画ID
     * @return 干燥程度 0.0-1.0，如果笔画不存在返回 1.0 (完全干燥)
     */
    fun getInkDryness(strokeId: String): Float

    /**
     * 检查渲染器是否已初始化
     */
    fun isInitialized(): Boolean

    /**
     * 释放资源
     */
    fun release()
}
