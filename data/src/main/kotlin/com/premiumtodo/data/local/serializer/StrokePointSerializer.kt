package com.premiumtodo.data.local.serializer

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Represents a single point in a stroke with all its properties.
 */
data class StrokePoint(
    val x: Float,
    val y: Float,
    val pressure: Float,
    val tiltX: Float,
    val tiltY: Float,
    val timestamp: Long
)

/**
 * Binary serializer for stroke points.
 * 
 * Each point is serialized as 24 bytes (6 floats):
 * - x: 4 bytes
 * - y: 4 bytes
 * - pressure: 4 bytes
 * - tiltX: 4 bytes
 * - tiltY: 4 bytes
 * - timestamp: 4 bytes (stored as float, millisecond precision is sufficient)
 * 
 * This is ~5-10x more efficient than JSON serialization.
 * 
 * Example: 500 points = 12KB (vs JSON ~60KB)
 */
object StrokePointSerializer {
    
    private const val FLOATS_PER_POINT = 6
    private const val BYTES_PER_FLOAT = 4
    const val BYTES_PER_POINT = FLOATS_PER_POINT * BYTES_PER_FLOAT // 24 bytes
    
    /**
     * Serializes a list of stroke points to a compact binary format.
     * 
     * @param points List of stroke points to serialize
     * @return ByteArray containing the serialized data
     */
    fun serialize(points: List<StrokePoint>): ByteArray {
        if (points.isEmpty()) {
            return ByteArray(0)
        }
        
        val buffer = ByteBuffer.allocate(points.size * BYTES_PER_POINT)
        buffer.order(ByteOrder.LITTLE_ENDIAN)
        
        points.forEach { point ->
            buffer.putFloat(point.x)
            buffer.putFloat(point.y)
            buffer.putFloat(point.pressure)
            buffer.putFloat(point.tiltX)
            buffer.putFloat(point.tiltY)
            buffer.putFloat(point.timestamp.toFloat())
        }
        
        return buffer.array()
    }
    
    /**
     * Deserializes a binary byte array back to a list of stroke points.
     * 
     * @param bytes ByteArray containing serialized stroke point data
     * @return List of deserialized stroke points
     * @throws IllegalArgumentException if byte array size is not a multiple of BYTES_PER_POINT
     */
    fun deserialize(bytes: ByteArray): List<StrokePoint> {
        if (bytes.isEmpty()) {
            return emptyList()
        }
        
        require(bytes.size % BYTES_PER_POINT == 0) {
            "Invalid byte array size: ${bytes.size}. Must be a multiple of $BYTES_PER_POINT"
        }
        
        val buffer = ByteBuffer.wrap(bytes)
        buffer.order(ByteOrder.LITTLE_ENDIAN)
        
        val pointCount = bytes.size / BYTES_PER_POINT
        val points = ArrayList<StrokePoint>(pointCount)
        
        repeat(pointCount) {
            points.add(
                StrokePoint(
                    x = buffer.getFloat(),
                    y = buffer.getFloat(),
                    pressure = buffer.getFloat(),
                    tiltX = buffer.getFloat(),
                    tiltY = buffer.getFloat(),
                    timestamp = buffer.getFloat().toLong()
                )
            )
        }
        
        return points
    }
    
    /**
     * Calculates the expected serialized size for a given number of points.
     * 
     * @param pointCount Number of points
     * @return Expected size in bytes
     */
    fun calculateSerializedSize(pointCount: Int): Int {
        return pointCount * BYTES_PER_POINT
    }
}
