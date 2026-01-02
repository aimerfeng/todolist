package com.premiumtodo.ink.renderer

import android.content.Context
import android.graphics.TextureView
import android.util.AttributeSet
import android.view.MotionEvent
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.Viewport
import com.premiumtodo.ink.brush.Brush
import com.premiumtodo.ink.predictor.PredictedPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * 墨水画布视图
 * 
 * 封装 TextureView 和 OpenGL 渲染器，提供简单的 API
 * 用于通过 AndroidView 集成到 Jetpack Compose
 * 
 * Requirements: 1.2, 1.3, 2.5, 2.6
 * 
 * Compose 集成示例:
 * ```kotlin
 * @Composable
 * fun InkCanvas(
 *     strokes: List<Stroke>,
 *     viewport: Viewport,
 *     modifier: Modifier = Modifier
 * ) {
 *     AndroidView(
 *         factory = { context ->
 *             InkCanvasView(context)
 *         },
 *         update = { view ->
 *             view.renderCanvas(strokes, viewport)
 *         },
 *         modifier = modifier
 *     )
 *     // Compose UI 元素自动浮在 TextureView 之上
 *     FloatingToolbar()
 * }
 * ```
 */
class InkCanvasView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : TextureView(context, attrs, defStyleAttr) {
    
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val renderer: InkRenderer = OpenGLInkRenderer()
    private val drynessManager: InkDrynessManager = InkDrynessManager(renderer, scope)
    
    // 当前笔刷
    private var currentBrush: Brush? = null
    
    // 触摸事件回调
    var onStrokeStart: (() -> Unit)? = null
    var onStrokeEnd: ((List<PredictedPoint>) -> Unit)? = null
    
    init {
        renderer.initialize(this)
        isOpaque = false
    }
    
    /**
     * 设置当前笔刷
     */
    fun setBrush(brush: Brush) {
        currentBrush = brush
    }
    
    /**
     * 渲染实时笔触点
     * 
     * @param points 预测的笔触点
     */
    fun renderStroke(points: List<PredictedPoint>) {
        currentBrush?.let { brush ->
            renderer.renderStroke(points, brush)
        }
    }
    
    /**
     * 渲染完整画布
     * 
     * @param strokes 所有笔画
     * @param viewport 当前视口
     */
    fun renderCanvas(strokes: List<Stroke>, viewport: Viewport) {
        renderer.renderCanvas(strokes, viewport)
    }
    
    /**
     * 开始新笔画的干燥动画
     * 
     * @param strokeId 笔画ID
     */
    fun startStrokeDrying(strokeId: String) {
        drynessManager.startDrying(strokeId)
    }
    
    /**
     * 获取笔画的干燥状态
     * 
     * @param strokeId 笔画ID
     * @return 干燥程度 0.0-1.0
     */
    fun getStrokeDryness(strokeId: String): Float {
        return renderer.getInkDryness(strokeId)
    }
    
    /**
     * 检查笔画是否已干燥
     */
    fun isStrokeDry(strokeId: String): Boolean {
        return drynessManager.isDry(strokeId)
    }
    
    /**
     * 释放资源
     */
    fun release() {
        drynessManager.release()
        renderer.release()
    }
    
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        release()
    }
}
