package com.premiumtodo.vision.thumbnail

/**
 * Configuration for thumbnail generation.
 */
object ThumbnailConfig {
    /** Thumbnail width in pixels */
    const val THUMBNAIL_WIDTH = 300

    /** Thumbnail height in pixels */
    const val THUMBNAIL_HEIGHT = 400

    /** WebP compression quality (0-100) */
    const val WEBP_QUALITY = 80

    /** Thumbnail file extension */
    const val FILE_EXTENSION = ".webp"

    /** Thumbnail cache directory name */
    const val CACHE_DIR_NAME = "thumbnails"
}
