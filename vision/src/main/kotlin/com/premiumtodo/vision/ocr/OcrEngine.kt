package com.premiumtodo.vision.ocr

import android.graphics.Bitmap
import com.premiumtodo.domain.model.Viewport

/**
 * OCR recognition engine interface.
 * Uses Google ML Kit Text Recognition v2 for handwriting recognition.
 *
 * Strategy:
 * - After user stops writing for 2 seconds (Debounce), silently execute OCR in background
 * - Capture screenshot of strokes in current viewport
 * - Store recognized text in FTS table for search
 */
interface OcrEngine {
    /**
     * Performs OCR recognition on a bitmap image.
     *
     * @param bitmap The bitmap containing handwritten strokes
     * @return List of recognized text results with positions
     */
    suspend fun recognizeText(bitmap: Bitmap): List<OcrResult>

    /**
     * Schedules OCR recognition with debounce (2 seconds delay).
     * Cancels any pending OCR task and schedules a new one.
     *
     * @param pageId The page ID to perform OCR on
     * @param viewport The current viewport for capturing visible content
     */
    fun scheduleOcr(pageId: String, viewport: Viewport)

    /**
     * Cancels any pending OCR task.
     */
    fun cancelPendingOcr()

    /**
     * Releases resources held by the OCR engine.
     */
    fun release()
}
