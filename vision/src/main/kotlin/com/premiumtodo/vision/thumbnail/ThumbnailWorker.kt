package com.premiumtodo.vision.thumbnail

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.premiumtodo.data.local.dao.StrokeDao
import com.premiumtodo.data.mapper.StrokeMapper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * WorkManager Worker for generating thumbnails in the background.
 *
 * This worker:
 * 1. Loads stroke data from database (binary format for fast deserialization)
 * 2. Uses software rendering to generate low-resolution bitmap
 * 3. Compresses to WebP format (80% quality)
 * 4. Saves to cache directory
 * 5. Updates database with thumbnail path
 */
@HiltWorker
class ThumbnailWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val strokeDao: StrokeDao,
    private val strokeMapper: StrokeMapper,
    private val thumbnailGenerator: ThumbnailGenerator
) : CoroutineWorker(context, params) {

    companion object {
        const val KEY_PAGE_ID = "pageId"
    }

    override suspend fun doWork(): Result {
        val pageId = inputData.getString(KEY_PAGE_ID) ?: return Result.failure()

        return try {
            // Load strokes from database
            val strokeEntities = strokeDao.getStrokesByPage(pageId)
            val strokes = strokeEntities.map { strokeMapper.toDomain(it) }

            // Generate thumbnail
            thumbnailGenerator.generateThumbnail(pageId, strokes)

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}
