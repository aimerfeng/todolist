package com.premiumtodo.vision.thumbnail

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.premiumtodo.data.local.dao.PageDao
import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.Stroke
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of ThumbnailGenerator using WorkManager for background processing.
 *
 * Features:
 * - Software rendering (no OpenGL) for background generation
 * - WebP compression for efficient storage
 * - Caching in app's cache directory
 * - Automatic cleanup on page deletion
 */
@Singleton
class ThumbnailGeneratorImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val pageDao: PageDao
) : ThumbnailGenerator {

    private val cacheDir: File by lazy {
        File(context.cacheDir, ThumbnailConfig.CACHE_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    private val strokePaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun scheduleThumbnailGeneration(pageId: String) {
        val workRequest = OneTimeWorkRequestBuilder<ThumbnailWorker>()
            .setInputData(workDataOf(ThumbnailWorker.KEY_PAGE_ID to pageId))
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "thumbnail_$pageId",
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
    }

    override suspend fun generateThumbnail(pageId: String, strokes: List<Stroke>): String =
        withContext(Dispatchers.IO) {
            val thumbnailFile = getThumbnailFile(pageId)

            // Create bitmap for rendering
            val bitmap = Bitmap.createBitmap(
                ThumbnailConfig.THUMBNAIL_WIDTH,
                ThumbnailConfig.THUMBNAIL_HEIGHT,
                Bitmap.Config.ARGB_8888
            )

            val canvas = Canvas(bitmap)

            // Fill with white background
            canvas.drawColor(Color.WHITE)

            if (strokes.isNotEmpty()) {
                // Calculate bounding box of all strokes
                val contentBounds = calculateContentBounds(strokes)

                // Calculate scale to fit content in thumbnail
                val scaleX = ThumbnailConfig.THUMBNAIL_WIDTH.toFloat() / 
                    (contentBounds.maxX - contentBounds.minX + 20f)
                val scaleY = ThumbnailConfig.THUMBNAIL_HEIGHT.toFloat() / 
                    (contentBounds.maxY - contentBounds.minY + 20f)
                val scale = minOf(scaleX, scaleY, 1f) // Don't scale up

                // Calculate offset to center content
                val offsetX = (ThumbnailConfig.THUMBNAIL_WIDTH - 
                    (contentBounds.maxX - contentBounds.minX) * scale) / 2f - 
                    contentBounds.minX * scale
                val offsetY = (ThumbnailConfig.THUMBNAIL_HEIGHT - 
                    (contentBounds.maxY - contentBounds.minY) * scale) / 2f - 
                    contentBounds.minY * scale

                // Render each stroke
                strokes.forEach { stroke ->
                    renderStroke(canvas, stroke, scale, offsetX, offsetY)
                }
            }

            // Compress and save as WebP
            FileOutputStream(thumbnailFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.WEBP, ThumbnailConfig.WEBP_QUALITY, out)
            }

            bitmap.recycle()

            // Update page entity with thumbnail path
            updatePageThumbnailPath(pageId, thumbnailFile.absolutePath)

            thumbnailFile.absolutePath
        }

    override fun getThumbnailPath(pageId: String): String? {
        val file = getThumbnailFile(pageId)
        return if (file.exists()) file.absolutePath else null
    }

    override fun deleteThumbnail(pageId: String) {
        val file = getThumbnailFile(pageId)
        if (file.exists()) {
            file.delete()
        }
    }

    override fun hasThumbnail(pageId: String): Boolean {
        return getThumbnailFile(pageId).exists()
    }

    private fun getThumbnailFile(pageId: String): File {
        return File(cacheDir, "$pageId${ThumbnailConfig.FILE_EXTENSION}")
    }

    private fun calculateContentBounds(strokes: List<Stroke>): BoundingBox {
        if (strokes.isEmpty()) {
            return BoundingBox(0f, 0f, ThumbnailConfig.THUMBNAIL_WIDTH.toFloat(), 
                ThumbnailConfig.THUMBNAIL_HEIGHT.toFloat())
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

    private fun renderStroke(
        canvas: Canvas,
        stroke: Stroke,
        scale: Float,
        offsetX: Float,
        offsetY: Float
    ) {
        if (stroke.points.isEmpty()) return

        strokePaint.color = stroke.color
        strokePaint.strokeWidth = 2f * scale // Simplified stroke width for thumbnail

        val path = Path()
        val firstPoint = stroke.points.first()
        path.moveTo(
            firstPoint.x * scale + offsetX,
            firstPoint.y * scale + offsetY
        )

        stroke.points.drop(1).forEach { point ->
            path.lineTo(
                point.x * scale + offsetX,
                point.y * scale + offsetY
            )
        }

        canvas.drawPath(path, strokePaint)
    }

    private suspend fun updatePageThumbnailPath(pageId: String, path: String) {
        val page = pageDao.getPageById(pageId)
        if (page != null) {
            pageDao.updatePage(page.copy(thumbnailPath = path))
        }
    }
}
