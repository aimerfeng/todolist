package com.premiumtodo.ink.recognizer

import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.PointF
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.StrokePoint
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.PI

/**
 * Implementation of ShapeRecognizer that analyzes strokes to identify symbols.
 * 
 * Requirements: 10.1, 10.2, 10.6
 */
@Singleton
class ShapeRecognizerImpl @Inject constructor() : ShapeRecognizer {
    
    private var settings = RecognitionSettings.DEFAULT
    
    override fun recognize(stroke: Stroke, context: RecognitionContext): RecognitionResult? {
        // If master toggle is disabled, return null for all strokes
        if (!settings.masterEnabled) {
            return null
        }
        
        // Need at least 3 points to recognize any shape
        if (stroke.points.size < 3) {
            return null
        }
        
        val threshold = settings.getConfidenceThreshold()
        
        // Try each enabled recognizer in order of priority
        val recognizers = listOf(
            { recognizeCheckbox(stroke, context) },
            { recognizeStrikethrough(stroke, context) },
            { recognizeStar(stroke) },
            { recognizeWavyLine(stroke, context) },
            { recognizeArrow(stroke) },
            { recognizeCircle(stroke, context) }
        )
        
        for (recognizer in recognizers) {
            val result = recognizer()
            if (result != null && result.confidence >= threshold && 
                settings.isSymbolEnabled(result.symbolType)) {
                return result
            }
        }
        
        return null
    }
    
    override fun getSettings(): RecognitionSettings = settings
    
    override fun updateSettings(settings: RecognitionSettings) {
        this.settings = settings
    }
    
    override fun getEnabledSymbols(): Set<SymbolType> {
        return SymbolType.values().filter { settings.isSymbolEnabled(it) }.toSet()
    }
    
    override fun setSymbolEnabled(type: SymbolType, enabled: Boolean) {
        val newEnabledSymbols = settings.enabledSymbols.toMutableMap()
        newEnabledSymbols[type] = enabled
        settings = settings.copy(enabledSymbols = newEnabledSymbols)
    }
    
    override fun setSensitivity(sensitivity: Float) {
        settings = settings.copy(sensitivity = sensitivity.coerceIn(0f, 1f))
    }
    
    override fun setMasterEnabled(enabled: Boolean) {
        settings = settings.copy(masterEnabled = enabled)
    }
    
    // ==================== Checkbox Recognition ====================
    
    /**
     * Recognizes checkbox shapes (closed rectangles).
     * Requirements: 7.1, 7.5, 7.6
     */
    internal fun recognizeCheckbox(stroke: Stroke, context: RecognitionContext): RecognitionResult.Checkbox? {
        if (!settings.isSymbolEnabled(SymbolType.CHECKBOX)) return null
        
        val points = stroke.points
        if (points.size < 4) return null
        
        // Check if shape is closed (start and end points are close)
        val closureGap = distance(points.first(), points.last())
        val perimeter = calculatePerimeter(points)
        
        // Closure gap should be less than 20% of perimeter
        if (perimeter <= 0 || closureGap / perimeter > 0.20f) {
            return null
        }
        
        // Calculate bounding box and aspect ratio
        val bounds = stroke.boundingBox
        val width = bounds.maxX - bounds.minX
        val height = bounds.maxY - bounds.minY
        
        if (width <= 0 || height <= 0) return null
        
        val aspectRatio = width / height
        
        // Aspect ratio should be between 0.5 and 2.0 for a checkbox
        if (aspectRatio < 0.5f || aspectRatio > 2.0f) {
            return null
        }
        
        // Check for rectangular shape by analyzing corners
        val rectangularity = calculateRectangularity(points, bounds)
        
        // Calculate confidence based on closure, aspect ratio, and rectangularity
        val closureScore = 1f - (closureGap / perimeter / 0.20f).coerceIn(0f, 1f)
        val aspectScore = 1f - abs(aspectRatio - 1f) / 1f // Prefer square-ish shapes
        val confidence = (closureScore * 0.3f + aspectScore * 0.3f + rectangularity * 0.4f)
        
        return if (confidence > 0.5f) {
            RecognitionResult.Checkbox(bounds, confidence)
        } else {
            null
        }
    }
    
    // ==================== Strikethrough Recognition ====================
    
    /**
     * Recognizes strikethrough lines (horizontal lines through text).
     * Requirements: 8.1
     */
    internal fun recognizeStrikethrough(stroke: Stroke, context: RecognitionContext): RecognitionResult.Strikethrough? {
        if (!settings.isSymbolEnabled(SymbolType.STRIKETHROUGH)) return null
        
        val points = stroke.points
        if (points.size < 2) return null
        
        // Check if stroke is roughly horizontal (within ±15 degrees)
        val angle = calculateStrokeAngle(points)
        val horizontalTolerance = 15f * (PI.toFloat() / 180f) // 15 degrees in radians
        
        if (abs(angle) > horizontalTolerance && abs(angle - PI.toFloat()) > horizontalTolerance) {
            return null
        }
        
        // Check if stroke passes through any task bounding boxes
        val intersectedTasks = context.taskBoundingBoxes.filter { taskInfo ->
            strokeIntersectsBoundingBox(stroke, taskInfo.boundingBox)
        }
        
        if (intersectedTasks.isEmpty()) {
            // Still might be a strikethrough if it's horizontal enough
            val straightness = calculateStraightness(points)
            val length = calculateStrokeLength(points)
            
            // Minimum length for strikethrough
            if (length < 30f) return null
            
            val confidence = straightness * 0.7f + 0.3f * (1f - abs(angle) / horizontalTolerance).coerceIn(0f, 1f)
            
            return if (confidence > 0.5f) {
                RecognitionResult.Strikethrough(emptyList(), null, confidence)
            } else {
                null
            }
        }
        
        // Found intersecting tasks
        val targetTask = intersectedTasks.firstOrNull()
        val targetStrokeIds = targetTask?.strokeIds ?: emptyList()
        
        val straightness = calculateStraightness(points)
        val confidence = straightness * 0.6f + 0.4f
        
        return RecognitionResult.Strikethrough(
            targetStrokeIds = targetStrokeIds,
            targetTaskId = targetTask?.taskId,
            confidence = confidence
        )
    }
    
    // ==================== Star Recognition ====================
    
    /**
     * Recognizes star symbols.
     * Requirements: 9.1
     */
    internal fun recognizeStar(stroke: Stroke): RecognitionResult.Star? {
        if (!settings.isSymbolEnabled(SymbolType.STAR)) return null
        
        val points = stroke.points
        if (points.size < 5) return null
        
        // Stars have multiple direction changes (typically 5 or 6 points)
        val directionChanges = countDirectionChanges(points)
        
        // A star typically has 8-12 significant direction changes
        if (directionChanges < 6 || directionChanges > 16) {
            return null
        }
        
        // Check if shape is roughly closed
        val closureGap = distance(points.first(), points.last())
        val bounds = stroke.boundingBox
        val size = maxOf(bounds.maxX - bounds.minX, bounds.maxY - bounds.minY)
        
        if (size <= 0) return null
        
        val closureRatio = closureGap / size
        
        // Calculate center position
        val centerX = (bounds.minX + bounds.maxX) / 2
        val centerY = (bounds.minY + bounds.maxY) / 2
        
        // Confidence based on direction changes and closure
        val directionScore = when {
            directionChanges in 8..12 -> 1f
            directionChanges in 6..8 || directionChanges in 12..14 -> 0.7f
            else -> 0.5f
        }
        val closureScore = if (closureRatio < 0.3f) 1f else (1f - closureRatio).coerceIn(0f, 1f)
        
        val confidence = directionScore * 0.6f + closureScore * 0.4f
        
        return if (confidence > 0.5f) {
            RecognitionResult.Star(PointF(centerX, centerY), confidence)
        } else {
            null
        }
    }
    
    // ==================== Wavy Line Recognition ====================
    
    /**
     * Recognizes wavy underlines.
     * Requirements: 9.3
     */
    internal fun recognizeWavyLine(stroke: Stroke, context: RecognitionContext): RecognitionResult.WavyLine? {
        if (!settings.isSymbolEnabled(SymbolType.WAVY_LINE)) return null
        
        val points = stroke.points
        if (points.size < 5) return null
        
        // Check for oscillating pattern (wavy)
        val oscillations = countOscillations(points)
        
        // A wavy line should have at least 2 oscillations
        if (oscillations < 2) return null
        
        // Check overall horizontal direction
        val angle = calculateStrokeAngle(points)
        val horizontalTolerance = 30f * (PI.toFloat() / 180f)
        
        if (abs(angle) > horizontalTolerance && abs(angle - PI.toFloat()) > horizontalTolerance) {
            return null
        }
        
        // Find task above the wavy line
        val strokeBounds = stroke.boundingBox
        val taskAbove = context.taskBoundingBoxes.find { taskInfo ->
            taskInfo.boundingBox.maxY < strokeBounds.minY + 20f && // Task is above
            taskInfo.boundingBox.minX < strokeBounds.maxX &&
            taskInfo.boundingBox.maxX > strokeBounds.minX
        }
        
        val oscillationScore = (oscillations.toFloat() / 4f).coerceIn(0.5f, 1f)
        val confidence = oscillationScore * 0.7f + 0.3f
        
        return if (confidence > 0.5f) {
            RecognitionResult.WavyLine(taskAbove?.taskId, confidence)
        } else {
            null
        }
    }
    
    // ==================== Arrow Recognition ====================
    
    /**
     * Recognizes arrow symbols.
     * Requirements: 9.4
     */
    internal fun recognizeArrow(stroke: Stroke): RecognitionResult.Arrow? {
        if (!settings.isSymbolEnabled(SymbolType.ARROW)) return null
        
        val points = stroke.points
        if (points.size < 3) return null
        
        // Arrows typically have a main line and an arrowhead (2-3 segments)
        val segments = identifySegments(points)
        
        if (segments.size < 2 || segments.size > 4) return null
        
        // Find the main direction
        val mainDirection = calculateMainDirection(points)
        
        // Check for arrowhead pattern at the end
        val hasArrowhead = detectArrowhead(points)
        
        if (!hasArrowhead) return null
        
        val direction = when {
            mainDirection > -PI / 4 && mainDirection <= PI / 4 -> Direction.RIGHT
            mainDirection > PI / 4 && mainDirection <= 3 * PI / 4 -> Direction.DOWN
            mainDirection > -3 * PI / 4 && mainDirection <= -PI / 4 -> Direction.UP
            else -> Direction.LEFT
        }
        
        val bounds = stroke.boundingBox
        val position = PointF((bounds.minX + bounds.maxX) / 2, (bounds.minY + bounds.maxY) / 2)
        
        val confidence = if (hasArrowhead) 0.75f else 0.5f
        
        return RecognitionResult.Arrow(direction, position, confidence)
    }
    
    // ==================== Circle Recognition ====================
    
    /**
     * Recognizes circle shapes.
     * Requirements: 9.5
     */
    internal fun recognizeCircle(stroke: Stroke, context: RecognitionContext): RecognitionResult.Circle? {
        if (!settings.isSymbolEnabled(SymbolType.CIRCLE)) return null
        
        val points = stroke.points
        if (points.size < 8) return null
        
        // Check if shape is closed
        val closureGap = distance(points.first(), points.last())
        val perimeter = calculatePerimeter(points)
        
        if (perimeter <= 0 || closureGap / perimeter > 0.25f) {
            return null
        }
        
        // Calculate circularity
        val bounds = stroke.boundingBox
        val width = bounds.maxX - bounds.minX
        val height = bounds.maxY - bounds.minY
        
        if (width <= 0 || height <= 0) return null
        
        val aspectRatio = width / height
        
        // Circle should have aspect ratio close to 1
        if (aspectRatio < 0.6f || aspectRatio > 1.67f) {
            return null
        }
        
        // Calculate how circular the shape is
        val circularity = calculateCircularity(points, bounds)
        
        val closureScore = 1f - (closureGap / perimeter / 0.25f).coerceIn(0f, 1f)
        val aspectScore = 1f - abs(aspectRatio - 1f)
        val confidence = closureScore * 0.3f + aspectScore * 0.3f + circularity * 0.4f
        
        // TODO: Extract enclosed text from context
        val enclosedText = ""
        
        return if (confidence > 0.5f) {
            RecognitionResult.Circle(enclosedText, bounds, confidence)
        } else {
            null
        }
    }
    
    // ==================== Helper Functions ====================
    
    private fun distance(p1: StrokePoint, p2: StrokePoint): Float {
        return hypot(p2.x - p1.x, p2.y - p1.y)
    }
    
    private fun calculatePerimeter(points: List<StrokePoint>): Float {
        if (points.size < 2) return 0f
        var perimeter = 0f
        for (i in 0 until points.size - 1) {
            perimeter += distance(points[i], points[i + 1])
        }
        return perimeter
    }
    
    private fun calculateStrokeLength(points: List<StrokePoint>): Float {
        return calculatePerimeter(points)
    }
    
    private fun calculateStrokeAngle(points: List<StrokePoint>): Float {
        if (points.size < 2) return 0f
        val first = points.first()
        val last = points.last()
        return atan2(last.y - first.y, last.x - first.x)
    }
    
    private fun calculateStraightness(points: List<StrokePoint>): Float {
        if (points.size < 2) return 1f
        
        val directDistance = distance(points.first(), points.last())
        val pathLength = calculatePerimeter(points)
        
        return if (pathLength > 0) (directDistance / pathLength).coerceIn(0f, 1f) else 0f
    }
    
    private fun calculateRectangularity(points: List<StrokePoint>, bounds: BoundingBox): Float {
        // Calculate how well the points fit a rectangle
        val width = bounds.maxX - bounds.minX
        val height = bounds.maxY - bounds.minY
        
        if (width <= 0 || height <= 0) return 0f
        
        // Count points near each edge
        val edgeThreshold = maxOf(width, height) * 0.15f
        var nearEdgeCount = 0
        
        for (point in points) {
            val nearLeft = abs(point.x - bounds.minX) < edgeThreshold
            val nearRight = abs(point.x - bounds.maxX) < edgeThreshold
            val nearTop = abs(point.y - bounds.minY) < edgeThreshold
            val nearBottom = abs(point.y - bounds.maxY) < edgeThreshold
            
            if (nearLeft || nearRight || nearTop || nearBottom) {
                nearEdgeCount++
            }
        }
        
        return (nearEdgeCount.toFloat() / points.size).coerceIn(0f, 1f)
    }
    
    private fun calculateCircularity(points: List<StrokePoint>, bounds: BoundingBox): Float {
        val centerX = (bounds.minX + bounds.maxX) / 2
        val centerY = (bounds.minY + bounds.maxY) / 2
        val expectedRadius = (bounds.maxX - bounds.minX + bounds.maxY - bounds.minY) / 4
        
        if (expectedRadius <= 0) return 0f
        
        var totalDeviation = 0f
        for (point in points) {
            val actualRadius = hypot(point.x - centerX, point.y - centerY)
            totalDeviation += abs(actualRadius - expectedRadius)
        }
        
        val avgDeviation = totalDeviation / points.size
        return (1f - avgDeviation / expectedRadius).coerceIn(0f, 1f)
    }
    
    private fun countDirectionChanges(points: List<StrokePoint>): Int {
        if (points.size < 3) return 0
        
        var changes = 0
        var prevAngle = atan2(
            points[1].y - points[0].y,
            points[1].x - points[0].x
        )
        
        for (i in 2 until points.size) {
            val angle = atan2(
                points[i].y - points[i - 1].y,
                points[i].x - points[i - 1].x
            )
            
            val angleDiff = abs(angle - prevAngle)
            if (angleDiff > PI / 6) { // 30 degree threshold
                changes++
            }
            prevAngle = angle
        }
        
        return changes
    }
    
    private fun countOscillations(points: List<StrokePoint>): Int {
        if (points.size < 3) return 0
        
        var oscillations = 0
        var prevDirection = 0 // 0 = unknown, 1 = up, -1 = down
        
        for (i in 1 until points.size) {
            val dy = points[i].y - points[i - 1].y
            val currentDirection = when {
                dy > 2f -> 1
                dy < -2f -> -1
                else -> prevDirection
            }
            
            if (prevDirection != 0 && currentDirection != 0 && currentDirection != prevDirection) {
                oscillations++
            }
            
            if (currentDirection != 0) {
                prevDirection = currentDirection
            }
        }
        
        return oscillations / 2 // Each full wave is 2 direction changes
    }
    
    private fun strokeIntersectsBoundingBox(stroke: Stroke, box: BoundingBox): Boolean {
        return stroke.boundingBox.intersects(box)
    }
    
    private fun identifySegments(points: List<StrokePoint>): List<List<StrokePoint>> {
        if (points.size < 2) return listOf(points)
        
        val segments = mutableListOf<MutableList<StrokePoint>>()
        var currentSegment = mutableListOf(points[0])
        var prevAngle = 0f
        
        for (i in 1 until points.size) {
            val angle = atan2(
                points[i].y - points[i - 1].y,
                points[i].x - points[i - 1].x
            )
            
            if (i > 1 && abs(angle - prevAngle) > PI / 4) {
                segments.add(currentSegment)
                currentSegment = mutableListOf(points[i - 1])
            }
            
            currentSegment.add(points[i])
            prevAngle = angle
        }
        
        if (currentSegment.isNotEmpty()) {
            segments.add(currentSegment)
        }
        
        return segments
    }
    
    private fun calculateMainDirection(points: List<StrokePoint>): Float {
        if (points.size < 2) return 0f
        
        // Use the direction from first to last point
        return atan2(
            points.last().y - points.first().y,
            points.last().x - points.first().x
        ).toFloat()
    }
    
    private fun detectArrowhead(points: List<StrokePoint>): Boolean {
        if (points.size < 5) return false
        
        // Look for a V-shape at the end of the stroke
        val lastPoints = points.takeLast(minOf(10, points.size / 3 + 1))
        if (lastPoints.size < 3) return false
        
        // Check for direction change near the end
        val directionChanges = countDirectionChanges(lastPoints)
        return directionChanges >= 1
    }
}
