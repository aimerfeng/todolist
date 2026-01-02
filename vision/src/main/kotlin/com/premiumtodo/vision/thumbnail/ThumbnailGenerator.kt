package com.premiumtodo.vision.thumbnail

import com.premiumtodo.domain.model.Stroke

/**
 * Thumbnail generator interface.
 * Uses WorkManager for background generation of page thumbnails.
 *
 * Strategy:
 * - Generate thumbnails when notebook is closed or saved
 * - Store low-resolution WebP images in local cache
 * - Store thumbnail path in database
 * - Load cached images in list views instead of real-time OpenGL rendering
 */
interface ThumbnailGenerator {

    /**
     * Schedules thumbnail generation as a background task using WorkManager.
     *
     * @param pageId The page ID to generate thumbnail for
     */
    fun scheduleThumbnailGeneration(pageId: String)

    /**
     * Generates a thumbnail synchronously.
     * Should be called from a background thread.
     *
     * @param pageId The page ID
     * @param strokes The strokes to render in the thumbnail
     * @return The file path of the generated thumbnail
     */
    suspend fun generateThumbnail(pageId: String, strokes: List<Stroke>): String

    /**
     * Gets the cached thumbnail path for a page.
     *
     * @param pageId The page ID
     * @return The thumbnail file path, or null if not yet generated
     */
    fun getThumbnailPath(pageId: String): String?

    /**
     * Deletes the cached thumbnail for a page.
     *
     * @param pageId The page ID
     */
    fun deleteThumbnail(pageId: String)

    /**
     * Checks if a thumbnail exists for a page.
     *
     * @param pageId The page ID
     * @return true if thumbnail exists
     */
    fun hasThumbnail(pageId: String): Boolean
}
