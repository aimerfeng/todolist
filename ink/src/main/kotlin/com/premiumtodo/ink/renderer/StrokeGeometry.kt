package com.premiumtodo.ink.renderer

import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.StrokePoint
import com.premiumtodo.ink.predictor.PredictedPoint
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.sqrt

/**
 * 笔触几何数据构建器
 * 将笔触点转换为 OpenGL 可渲染的三角形带
 * 
 * Requirements: 1.2, 1.3
 */
class StrokeGeometry {
    
    /**
     * 从 PredictedPoint 列表构建顶点数据
     * 
     * @param points 笔触点列表
     * @param widthCalculator 宽度计算函数
     * @return 顶点数据 (position.x, position.y, width, pressure, normal.x, normal.y)
     */
    fun buildFromPredictedPoints(
        points: List<PredictedPoint>,
        widthCalculator: (Float, Float, Float) -> Float
    ): FloatBuffer? {
        if (points.size < 2) return null
        
        // 每个点生成2个顶点 (左右两侧)
        // 每个顶点6个float: x, y, width, pressure, normalX, normalY
        val vertexCount = points.size * 2
        val floatsPerVertex = 6
        val buffer = createFloatBuffer(vertexCount * floatsPerVertex)
        
        for (i in points.indices) {
            val point = points[i]
            val width = widthCalculator(point.pressure, point.tiltX, point.tiltY)
            
            // 计算切线方向
            val tangent = calculateTangent(points, i)
            
            // 法线是切线的垂直方向
            val normalX = -tangent.second
            val normalY = tangent.first
            
            // 左侧顶点
            buffer.put(point.x)
            buffer.put(point.y)
            buffer.put(width)
            buffer.put(point.pressure)
            buffer.put(-normalX)
            buffer.put(-normalY)
            
            // 右侧顶点
            buffer.put(point.x)
            buffer.put(point.y)
            buffer.put(width)
            buffer.put(point.pressure)
            buffer.put(normalX)
            buffer.put(normalY)
        }
        
        buffer.flip()
        return buffer
    }

    /**
     * 从 StrokePoint 列表构建顶点数据
     */
    fun buildFromStrokePoints(
        points: List<StrokePoint>,
        widthCalculator: (Float, Float, Float) -> Float
    ): FloatBuffer? {
        if (points.size < 2) return null
        
        val vertexCount = points.size * 2
        val floatsPerVertex = 6
        val buffer = createFloatBuffer(vertexCount * floatsPerVertex)
        
        for (i in points.indices) {
            val point = points[i]
            val width = widthCalculator(point.pressure, point.tiltX, point.tiltY)
            
            val tangent = calculateTangentFromStrokePoints(points, i)
            val normalX = -tangent.second
            val normalY = tangent.first
            
            // 左侧顶点
            buffer.put(point.x)
            buffer.put(point.y)
            buffer.put(width)
            buffer.put(point.pressure)
            buffer.put(-normalX)
            buffer.put(-normalY)
            
            // 右侧顶点
            buffer.put(point.x)
            buffer.put(point.y)
            buffer.put(width)
            buffer.put(point.pressure)
            buffer.put(normalX)
            buffer.put(normalY)
        }
        
        buffer.flip()
        return buffer
    }

    /**
     * 计算点的切线方向 (归一化)
     */
    private fun calculateTangent(points: List<PredictedPoint>, index: Int): Pair<Float, Float> {
        val dx: Float
        val dy: Float
        
        when {
            index == 0 -> {
                dx = points[1].x - points[0].x
                dy = points[1].y - points[0].y
            }
            index == points.lastIndex -> {
                dx = points[index].x - points[index - 1].x
                dy = points[index].y - points[index - 1].y
            }
            else -> {
                dx = points[index + 1].x - points[index - 1].x
                dy = points[index + 1].y - points[index - 1].y
            }
        }
        
        val length = sqrt(dx * dx + dy * dy)
        return if (length > 0.0001f) {
            Pair(dx / length, dy / length)
        } else {
            Pair(1f, 0f)
        }
    }

    private fun calculateTangentFromStrokePoints(points: List<StrokePoint>, index: Int): Pair<Float, Float> {
        val dx: Float
        val dy: Float
        
        when {
            index == 0 -> {
                dx = points[1].x - points[0].x
                dy = points[1].y - points[0].y
            }
            index == points.lastIndex -> {
                dx = points[index].x - points[index - 1].x
                dy = points[index].y - points[index - 1].y
            }
            else -> {
                dx = points[index + 1].x - points[index - 1].x
                dy = points[index + 1].y - points[index - 1].y
            }
        }
        
        val length = sqrt(dx * dx + dy * dy)
        return if (length > 0.0001f) {
            Pair(dx / length, dy / length)
        } else {
            Pair(1f, 0f)
        }
    }

    private fun createFloatBuffer(size: Int): FloatBuffer {
        return ByteBuffer.allocateDirect(size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
    }

    companion object {
        const val FLOATS_PER_VERTEX = 6
        const val BYTES_PER_VERTEX = FLOATS_PER_VERTEX * 4
    }
}
