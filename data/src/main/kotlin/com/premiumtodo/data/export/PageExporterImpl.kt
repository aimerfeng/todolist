package com.premiumtodo.data.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.pdf.PdfDocument
import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.Stroke
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of PageExporter for PDF and PNG export.
 * 
 * Features:
 * - High-resolution PDF export (300 DPI)
 * - PNG export with configurable dimensions
 * - Software rendering for consistent output
 * - Anti-aliased stroke rendering
 * 
 * Requirements: 16.5, 16.6
 */
@Singleton
class PageExporterImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PageExporter {

    private val exportDir: File by lazy {
        File(context.getExternalFilesDir(null), ExportConfig.EXPORT_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    private val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)

    private val strokePaint = Paint().apply {
        isAntiAlias = ExportConfig.ANTI_ALIAS_ENABLED
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    /**
     * Export a page to PDF format with high-resolution rendering.
     * 
     * Requirements: 16.5
     */
    override suspend fun exportToPdf(
        pageId: String,
        strokes: List<Stroke>,
        fileName: String?
    ): ExportResult = withContext(Dispatchers.IO) {
        try {
            val outputFileName = fileName ?: generateFileName(pageId, ExportFormat.PDF)
            val outputFile = File(exportDir, "$outputFileName${ExportConfig.PDF_EXTENSION}")

            // Create PDF document
            val pdfDocument = PdfDocument()

            // Create page info with standard letter size
            val pageInfo = PdfDocument.PageInfo.Builder(
                ExportConfig.PDF_PAGE_WIDTH_POINTS,
                ExportConfig.PDF_PAGE_HEIGHT_POINTS,
                1
            ).create()

            // Start a page
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            // Fill with white background
            canvas.drawColor(ExportConfig.BACKGROUND_COLOR)

            if (strokes.isNotEmpty()) {
                // Calculate content bounds and scale
                val contentBounds = calculateContentBounds(strokes)
                val renderParams = calculateRenderParams(
                    contentBounds,
                    ExportConfig.PDF_PAGE_WIDTH_POINTS.toFloat(),
                    ExportConfig.PDF_PAGE_HEIGHT_POINTS.toFloat()
                )

                // Render strokes with high quality
                strokes.forEach { stroke ->
                    renderStrokeHighRes(
                        canvas,
                        stroke,
                        renderParams.scale,
                        renderParams.offsetX,
                        renderParams.offsetY,
                        isPdf = true
                    )
                }
            }

            // Finish the page
            pdfDocument.finishPage(page)

            // Write to file
            FileOutputStream(outputFile).use { out ->
                pdfDocument.writeTo(out)
            }

            pdfDocument.close()

            ExportResult.Success(outputFile, ExportFormat.PDF)
        } catch (e: Exception) {
            ExportResult.Failure("Failed to export PDF: ${e.message}", e)
        }
    }

    /**
     * Export a page to PNG image format.
     * 
     * Requirements: 16.6
     */
    override suspend fun exportToPng(
        pageId: String,
        strokes: List<Stroke>,
        fileName: String?,
        width: Int,
        height: Int
    ): ExportResult = withContext(Dispatchers.IO) {
        try {
            // Clamp dimensions to max values
            val clampedWidth = width.coerceIn(1, ExportConfig.PNG_MAX_WIDTH)
            val clampedHeight = height.coerceIn(1, ExportConfig.PNG_MAX_HEIGHT)

            val outputFileName = fileName ?: generateFileName(pageId, ExportFormat.PNG)
            val outputFile = File(exportDir, "$outputFileName${ExportConfig.PNG_EXTENSION}")

            // Create bitmap
            val bitmap = Bitmap.createBitmap(
                clampedWidth,
                clampedHeight,
                Bitmap.Config.ARGB_8888
            )

            val canvas = Canvas(bitmap)

            // Fill with white background
            canvas.drawColor(ExportConfig.BACKGROUND_COLOR)

            if (strokes.isNotEmpty()) {
                // Calculate content bounds and scale
                val contentBounds = calculateContentBounds(strokes)
                val renderParams = calculateRenderParams(
                    contentBounds,
                    clampedWidth.toFloat(),
                    clampedHeight.toFloat()
                )

                // Render strokes
                strokes.forEach { stroke ->
                    renderStrokeHighRes(
                        canvas,
                        stroke,
                        renderParams.scale,
                        renderParams.offsetX,
                        renderParams.offsetY,
                        isPdf = false
                    )
                }
            }

            // Write to file as PNG
            FileOutputStream(outputFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, ExportConfig.PNG_QUALITY, out)
            }

            bitmap.recycle()

            ExportResult.Success(outputFile, ExportFormat.PNG)
        } catch (e: Exception) {
            ExportResult.Failure("Failed to export PNG: ${e.message}", e)
        }
    }

    override fun getExportDirectory(): String = exportDir.absolutePath

    override fun deleteExport(filePath: String): Boolean {
        return try {
            File(filePath).delete()
        } catch (e: Exception) {
            false
        }
    }

    override fun listExports(): List<String> {
        return exportDir.listFiles()
            ?.filter { it.isFile && (it.name.endsWith(ExportConfig.PDF_EXTENSION) || 
                       it.name.endsWith(ExportConfig.PNG_EXTENSION)) }
            ?.map { it.absolutePath }
            ?: emptyList()
    }


    /**
     * Generate a filename based on page ID and timestamp.
     */
    private fun generateFileName(pageId: String, format: ExportFormat): String {
        val timestamp = dateFormat.format(Date())
        val formatSuffix = format.name.lowercase()
        return "page_${pageId}_${timestamp}_$formatSuffix"
    }

    /**
     * Calculate the bounding box containing all strokes.
     */
    private fun calculateContentBounds(strokes: List<Stroke>): BoundingBox {
        if (strokes.isEmpty()) {
            return BoundingBox(0f, 0f, 100f, 100f)
        }

        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = Float.MIN_VALUE
        var maxY = Float.MIN_VALUE

        strokes.forEach { stroke ->
            minX = minOf(minX, stroke.boundingBox.minX)
            minY = minOf(minY, stroke.boundingBox.minY)
            maxX = maxOf(maxX, stroke.boundingBox.maxX)
            maxY = maxOf(maxY, stroke.boundingBox.maxY)
        }

        return BoundingBox(minX, minY, maxX, maxY)
    }

    /**
     * Calculate rendering parameters (scale and offset) to fit content in output.
     */
    private fun calculateRenderParams(
        contentBounds: BoundingBox,
        outputWidth: Float,
        outputHeight: Float
    ): RenderParams {
        val contentWidth = contentBounds.maxX - contentBounds.minX
        val contentHeight = contentBounds.maxY - contentBounds.minY

        // Add margin
        val availableWidth = outputWidth - (ExportConfig.CONTENT_MARGIN * 2)
        val availableHeight = outputHeight - (ExportConfig.CONTENT_MARGIN * 2)

        // Calculate scale to fit content
        val scaleX = if (contentWidth > 0) availableWidth / contentWidth else 1f
        val scaleY = if (contentHeight > 0) availableHeight / contentHeight else 1f
        val scale = minOf(scaleX, scaleY, 2f) // Cap at 2x to avoid over-scaling small content

        // Calculate offset to center content
        val scaledWidth = contentWidth * scale
        val scaledHeight = contentHeight * scale
        val offsetX = (outputWidth - scaledWidth) / 2f - contentBounds.minX * scale
        val offsetY = (outputHeight - scaledHeight) / 2f - contentBounds.minY * scale

        return RenderParams(scale, offsetX, offsetY)
    }

    /**
     * Render a stroke with high-resolution settings.
     */
    private fun renderStrokeHighRes(
        canvas: Canvas,
        stroke: Stroke,
        scale: Float,
        offsetX: Float,
        offsetY: Float,
        isPdf: Boolean
    ) {
        if (stroke.points.isEmpty()) return

        strokePaint.color = stroke.color
        
        // Calculate stroke width based on pressure and scale
        val baseWidth = if (isPdf) {
            // For PDF, use points-based width
            2f * scale
        } else {
            // For PNG, use pixel-based width with multiplier for high-res
            ExportConfig.STROKE_WIDTH_MULTIPLIER * scale
        }

        // Build path from stroke points
        val path = Path()
        val firstPoint = stroke.points.first()
        path.moveTo(
            firstPoint.x * scale + offsetX,
            firstPoint.y * scale + offsetY
        )

        // Use quadratic bezier curves for smoother rendering
        if (stroke.points.size >= 3) {
            for (i in 1 until stroke.points.size - 1) {
                val p0 = stroke.points[i - 1]
                val p1 = stroke.points[i]
                val p2 = stroke.points[i + 1]

                // Calculate control point
                val midX = (p1.x + p2.x) / 2f
                val midY = (p1.y + p2.y) / 2f

                path.quadTo(
                    p1.x * scale + offsetX,
                    p1.y * scale + offsetY,
                    midX * scale + offsetX,
                    midY * scale + offsetY
                )

                // Adjust stroke width based on pressure for variable width effect
                strokePaint.strokeWidth = baseWidth * (0.5f + p1.pressure * 0.5f)
            }

            // Draw to last point
            val lastPoint = stroke.points.last()
            path.lineTo(
                lastPoint.x * scale + offsetX,
                lastPoint.y * scale + offsetY
            )
        } else {
            // For strokes with 1-2 points, just draw lines
            stroke.points.drop(1).forEach { point ->
                path.lineTo(
                    point.x * scale + offsetX,
                    point.y * scale + offsetY
                )
            }
        }

        // Set final stroke width (average pressure)
        val avgPressure = stroke.points.map { it.pressure }.average().toFloat()
        strokePaint.strokeWidth = baseWidth * (0.5f + avgPressure * 0.5f)

        canvas.drawPath(path, strokePaint)
    }

    /**
     * Parameters for rendering strokes.
     */
    private data class RenderParams(
        val scale: Float,
        val offsetX: Float,
        val offsetY: Float
    )
}
