package com.premiumtodo.data.export

import java.io.File

/**
 * Result of an export operation.
 */
sealed class ExportResult {
    /**
     * Export completed successfully.
     * @param file The exported file
     * @param format The export format used
     */
    data class Success(
        val file: File,
        val format: ExportFormat
    ) : ExportResult()
    
    /**
     * Export failed with an error.
     * @param message Error description
     * @param cause Optional underlying exception
     */
    data class Failure(
        val message: String,
        val cause: Throwable? = null
    ) : ExportResult()
}
