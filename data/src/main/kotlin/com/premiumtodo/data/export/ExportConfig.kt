package com.premiumtodo.data.export

/**
 * Configuration constants for export functionality.
 */
object ExportConfig {
    // PDF Export Settings
    const val PDF_DPI = 300
    const val PDF_PAGE_WIDTH_INCHES = 8.5f
    const val PDF_PAGE_HEIGHT_INCHES = 11f
    const val PDF_PAGE_WIDTH_POINTS = (PDF_PAGE_WIDTH_INCHES * 72).toInt() // 612 points
    const val PDF_PAGE_HEIGHT_POINTS = (PDF_PAGE_HEIGHT_INCHES * 72).toInt() // 792 points
    
    // High resolution rendering for PDF (300 DPI)
    const val PDF_RENDER_WIDTH = (PDF_PAGE_WIDTH_INCHES * PDF_DPI).toInt() // 2550 pixels
    const val PDF_RENDER_HEIGHT = (PDF_PAGE_HEIGHT_INCHES * PDF_DPI).toInt() // 3300 pixels
    
    // PNG Export Settings
    const val PNG_DEFAULT_WIDTH = 2048
    const val PNG_DEFAULT_HEIGHT = 2048
    const val PNG_MAX_WIDTH = 4096
    const val PNG_MAX_HEIGHT = 4096
    const val PNG_QUALITY = 100 // PNG is lossless, but this affects compression level
    
    // Export directory name
    const val EXPORT_DIR_NAME = "exports"
    
    // File extensions
    const val PDF_EXTENSION = ".pdf"
    const val PNG_EXTENSION = ".png"
    
    // Stroke rendering settings for high-res export
    const val STROKE_WIDTH_MULTIPLIER = 3f // Scale up stroke width for high-res
    const val ANTI_ALIAS_ENABLED = true
    
    // Background color (white)
    const val BACKGROUND_COLOR = 0xFFFFFFFF.toInt()
    
    // Margin in pixels for content padding
    const val CONTENT_MARGIN = 50f
}
