package com.premiumtodo.ink.renderer

import android.graphics.SurfaceTexture
import android.opengl.GLES30
import android.opengl.Matrix
import android.view.TextureView
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.Viewport
import com.premiumtodo.ink.brush.Brush
import com.premiumtodo.ink.predictor.PredictedPoint
import java.util.concurrent.ConcurrentHashMap
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLContext
import javax.microedition.khronos.egl.EGLDisplay
import javax.microedition.khronos.egl.EGLSurface

/**
 * OpenGL ES 3.0 墨水渲染器实现
 * 
 * 使用 TextureView 而非 SurfaceView 以确保正确的 Z-ordering
 * 支持与 Jetpack Compose 通过 AndroidView 集成
 * 
 * Requirements: 1.2, 1.3, 1.4, 2.5, 2.6
 */
class OpenGLInkRenderer : InkRenderer, TextureView.SurfaceTextureListener {
    
    private var textureView: TextureView? = null
    private var surfaceTexture: SurfaceTexture? = null
    
    // EGL 相关
    private var egl: EGL10? = null
    private var eglDisplay: EGLDisplay? = null
    private var eglContext: EGLContext? = null
    private var eglSurface: EGLSurface? = null
    private var eglConfig: EGLConfig? = null
    
    // 着色器程序
    private var strokeShader: ShaderProgram? = null
    
    // 几何构建器
    private val strokeGeometry = StrokeGeometry()
    
    // 矩阵
    private val mvpMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    
    // 画布尺寸
    private var surfaceWidth = 0
    private var surfaceHeight = 0
    
    // 墨水干燥状态追踪
    private val inkDrynessMap = ConcurrentHashMap<String, Float>()
    
    // 初始化状态
    @Volatile
    private var initialized = false
    
    // 渲染线程锁
    private val renderLock = Any()

    override fun initialize(textureView: TextureView) {
        this.textureView = textureView
        textureView.surfaceTextureListener = this
        textureView.isOpaque = false
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        synchronized(renderLock) {
            surfaceTexture = surface
            surfaceWidth = width
            surfaceHeight = height
            initializeEGL(surface)
            initializeGL()
            initialized = true
        }
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        synchronized(renderLock) {
            surfaceWidth = width
            surfaceHeight = height
            GLES30.glViewport(0, 0, width, height)
            updateProjectionMatrix()
        }
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        release()
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
        // 不需要处理
    }

    override fun renderStroke(points: List<PredictedPoint>, brush: Brush) {
        if (!initialized) return
        
        synchronized(renderLock) {
            makeCurrent()
            
            val vertexBuffer = strokeGeometry.buildFromPredictedPoints(points) { pressure, tiltX, tiltY ->
                brush.calculateWidth(pressure, tiltX, tiltY)
            } ?: return
            
            strokeShader?.use()
            strokeShader?.setUniformMatrix4fv("uMVPMatrix", mvpMatrix)
            strokeShader?.setUniform1f("uDryness", 0f) // 新笔触是湿的
            strokeShader?.setUniform1f("uOpacity", 1f)
            
            // 设置颜色 (默认黑色)
            strokeShader?.setUniform4f("uColor", 0f, 0f, 0f, 1f)
            
            drawStrokeGeometry(vertexBuffer, points.size * 2)
            
            swapBuffers()
        }
    }

    override fun renderCanvas(strokes: List<Stroke>, viewport: Viewport) {
        if (!initialized) return
        
        synchronized(renderLock) {
            makeCurrent()
            
            // 清除画布
            GLES30.glClearColor(1f, 1f, 1f, 1f) // 白色背景
            GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT)
            
            // 更新视口矩阵
            updateViewMatrix(viewport)
            Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)
            
            // 渲染所有笔画
            strokeShader?.use()
            strokeShader?.setUniformMatrix4fv("uMVPMatrix", mvpMatrix)
            
            for (stroke in strokes) {
                renderSingleStroke(stroke)
            }
            
            swapBuffers()
        }
    }

    override fun updateInkDryness(strokeId: String, dryness: Float) {
        inkDrynessMap[strokeId] = dryness.coerceIn(0f, 1f)
    }

    override fun getInkDryness(strokeId: String): Float {
        return inkDrynessMap[strokeId] ?: 1f
    }

    override fun isInitialized(): Boolean = initialized

    override fun release() {
        synchronized(renderLock) {
            initialized = false
            
            strokeShader?.release()
            strokeShader = null
            
            releaseEGL()
            
            inkDrynessMap.clear()
            textureView = null
            surfaceTexture = null
        }
    }

    private fun initializeEGL(surfaceTexture: SurfaceTexture) {
        egl = EGLContext.getEGL() as EGL10
        eglDisplay = egl?.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY)
        
        val version = IntArray(2)
        egl?.eglInitialize(eglDisplay, version)
        
        val configAttribs = intArrayOf(
            EGL10.EGL_RENDERABLE_TYPE, 4, // EGL_OPENGL_ES2_BIT
            EGL10.EGL_RED_SIZE, 8,
            EGL10.EGL_GREEN_SIZE, 8,
            EGL10.EGL_BLUE_SIZE, 8,
            EGL10.EGL_ALPHA_SIZE, 8,
            EGL10.EGL_DEPTH_SIZE, 0,
            EGL10.EGL_STENCIL_SIZE, 0,
            EGL10.EGL_NONE
        )
        
        val configs = arrayOfNulls<EGLConfig>(1)
        val numConfigs = IntArray(1)
        egl?.eglChooseConfig(eglDisplay, configAttribs, configs, 1, numConfigs)
        eglConfig = configs[0]
        
        val contextAttribs = intArrayOf(
            0x3098, 3, // EGL_CONTEXT_CLIENT_VERSION = 3 (OpenGL ES 3.0)
            EGL10.EGL_NONE
        )
        
        eglContext = egl?.eglCreateContext(eglDisplay, eglConfig, EGL10.EGL_NO_CONTEXT, contextAttribs)
        eglSurface = egl?.eglCreateWindowSurface(eglDisplay, eglConfig, surfaceTexture, null)
        
        makeCurrent()
    }

    private fun initializeGL() {
        GLES30.glViewport(0, 0, surfaceWidth, surfaceHeight)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        
        // 创建着色器程序
        strokeShader = ShaderProgram(
            InkShaders.STROKE_VERTEX_SHADER,
            InkShaders.STROKE_FRAGMENT_SHADER
        )
        
        updateProjectionMatrix()
        Matrix.setIdentityM(viewMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)
    }

    private fun updateProjectionMatrix() {
        // 正交投影，坐标系与屏幕像素对应
        Matrix.orthoM(
            projectionMatrix, 0,
            0f, surfaceWidth.toFloat(),
            surfaceHeight.toFloat(), 0f,
            -1f, 1f
        )
    }

    private fun updateViewMatrix(viewport: Viewport) {
        Matrix.setIdentityM(viewMatrix, 0)
        Matrix.scaleM(viewMatrix, 0, viewport.scale, viewport.scale, 1f)
        Matrix.translateM(viewMatrix, 0, -viewport.offsetX, -viewport.offsetY, 0f)
    }

    private fun renderSingleStroke(stroke: Stroke) {
        val vertexBuffer = strokeGeometry.buildFromStrokePoints(stroke.points) { pressure, tiltX, tiltY ->
            // 使用默认宽度计算，实际应该从 brush 获取
            2f + pressure * 6f
        } ?: return
        
        val dryness = getInkDryness(stroke.id)
        strokeShader?.setUniform1f("uDryness", dryness)
        strokeShader?.setUniform1f("uOpacity", 1f)
        
        // 解析颜色
        val alpha = ((stroke.color shr 24) and 0xFF) / 255f
        val red = ((stroke.color shr 16) and 0xFF) / 255f
        val green = ((stroke.color shr 8) and 0xFF) / 255f
        val blue = (stroke.color and 0xFF) / 255f
        strokeShader?.setUniform4f("uColor", red, green, blue, alpha)
        
        drawStrokeGeometry(vertexBuffer, stroke.points.size * 2)
    }

    private fun drawStrokeGeometry(vertexBuffer: java.nio.FloatBuffer, vertexCount: Int) {
        // 创建 VAO 和 VBO
        val vao = IntArray(1)
        val vbo = IntArray(1)
        
        GLES30.glGenVertexArrays(1, vao, 0)
        GLES30.glGenBuffers(1, vbo, 0)
        
        GLES30.glBindVertexArray(vao[0])
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo[0])
        GLES30.glBufferData(
            GLES30.GL_ARRAY_BUFFER,
            vertexCount * StrokeGeometry.BYTES_PER_VERTEX,
            vertexBuffer,
            GLES30.GL_DYNAMIC_DRAW
        )
        
        val stride = StrokeGeometry.BYTES_PER_VERTEX
        
        // Position (x, y)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, stride, 0)
        GLES30.glEnableVertexAttribArray(0)
        
        // Width
        GLES30.glVertexAttribPointer(1, 1, GLES30.GL_FLOAT, false, stride, 8)
        GLES30.glEnableVertexAttribArray(1)
        
        // Pressure
        GLES30.glVertexAttribPointer(2, 1, GLES30.GL_FLOAT, false, stride, 12)
        GLES30.glEnableVertexAttribArray(2)
        
        // Normal (x, y)
        GLES30.glVertexAttribPointer(3, 2, GLES30.GL_FLOAT, false, stride, 16)
        GLES30.glEnableVertexAttribArray(3)
        
        // 绘制三角形带
        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, vertexCount)
        
        // 清理
        GLES30.glBindVertexArray(0)
        GLES30.glDeleteBuffers(1, vbo, 0)
        GLES30.glDeleteVertexArrays(1, vao, 0)
    }

    private fun makeCurrent() {
        egl?.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)
    }

    private fun swapBuffers() {
        egl?.eglSwapBuffers(eglDisplay, eglSurface)
    }

    private fun releaseEGL() {
        egl?.eglMakeCurrent(eglDisplay, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT)
        egl?.eglDestroySurface(eglDisplay, eglSurface)
        egl?.eglDestroyContext(eglDisplay, eglContext)
        egl?.eglTerminate(eglDisplay)
        
        eglSurface = null
        eglContext = null
        eglDisplay = null
        egl = null
    }
}
