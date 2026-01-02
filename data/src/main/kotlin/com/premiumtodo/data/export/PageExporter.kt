package com.premiumtodo.data.export

import com.premiumtodo.domain.model.Stroke

/**
 * Interface for exporting pages to various formats.
 * 
 * Requirements: 16.5, 16.6
 */
interface PageExporter {
    /**
     * Export a page to PDF format with high-resolution rendering.
     * 
     * @param pageId The ID of the page to export
     * @param strokes The strokes on the page
     * @param fileName Optional custom filename (without extension)
     * @return ExportResult indicating success or failure
     * 
     * Requirements: 16.5 - THE Sync_Service SHALL support export to PDF with high-resolution rendering
     */
    suspend fun exportToPdf(
        pageId: String,
        strokes: List<Stroke>,
        fileName: String? = null
    ): ExportResult
    
    /**
     * Export a page to PNG image format.
     * 
     * @param pageId The ID of the page to export
     * @param strokes The strokes on the page
     * @param fileName Optional custom filename (without extension)
     * @param width Optional custom width (defaults to ExportConfig.PNG_DEFAULT_WIDTH)
     * @param height Optional custom height (defaults to ExportConfig.PNG_DEFAULT_HEIGHT)
     * @return ExportResult indicating success or failure
     * 
     * Requirements: 16.6 - THE Sync_Service SHALL support export to PNG image format
     */
    suspend fun exportToPng(
        pageId: String,
        strokes: List<Stroke>,
        fileName: String? = null,
        width: Int = ExportConfig.PNG_DEFAULT_WIDTH,
        height: Int = ExportConfig.PNG_DEFAULT_HEIGHT
    ): ExportResult
    
    /**
     * Get the export directory path.
     * 
     * @return The absolute path to the export directory
     */
    fun getExportDirectory(): String
    
    /**
     * Delete an exported file.
     * 
     * @param filePath The path to the file to delete
     * @return true if deletion was successful, false otherwise
     */
    fun deleteExport(filePath: String): Boolean
    
    /**
     * List all exported files.
     * 
     * @return List of exported file paths
     */
    fun listExports(): List<String>
}
