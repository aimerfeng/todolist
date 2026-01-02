package com.premiumtodo.vision.ocr

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.Viewport
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Implementation of OCR Engine using Google ML Kit Text Recognition v2.
 *
 * Features:
 * - Debounce mechanism: waits 2 seconds after last stroke before triggering OCR
 * - Background processing: runs OCR on IO dispatcher
 * - Automatic resource cleanup
 */
@Singleton
class OcrEngineImpl @Inject constructor() : OcrEngine {

    companion object {
        /** Debounce delay in milliseconds */
        const val DEBOUNCE_DELAY_MS = 2000L
    }

    private val textRecognizer: TextRecognizer = TextRecognition.getClient(
        TextRecognizerOptions.DEFAULT_OPTIONS
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pendingOcrJob: Job? = null

    /** Callback for when OCR completes - can be set by clients */
    var onOcrComplete: ((pageId: String, results: List<OcrResult>) -> Unit)? = null

    /** Callback for capturing bitmap from canvas - must be set by clients */
    var bitmapProvider: ((pageId: String, viewport: Viewport) -> Bitmap?)? = null

    override suspend fun recognizeText(bitmap: Bitmap): List<OcrResult> {
        val inputImage = InputImage.fromBitmap(bitmap, 0)

        return suspendCancellableCoroutine { continuation ->
            textRecognizer.process(inputImage)
                .addOnSuccessListener { visionText ->
                    val results = visionText.textBlocks.flatMap { block ->
                        block.lines.map { line ->
                            val rect = line.boundingBox
                            OcrResult(
                                text = line.text,
                                boundingBox = if (rect != null) {
                                    BoundingBox(
                                        minX = rect.left.toFloat(),
                                        minY = rect.top.toFloat(),
                                        maxX = rect.right.toFloat(),
                                        maxY = rect.bottom.toFloat()
                                    )
                                } else {
                                    BoundingBox.EMPTY
                                },
                                confidence = line.confidence ?: 0.8f,
                                strokeIds = emptyList() // Will be populated by caller
                            )
                        }
                    }
                    continuation.resume(results)
                }
                .addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }
        }
    }

    override fun scheduleOcr(pageId: String, viewport: Viewport) {
        // Cancel any pending OCR job
        pendingOcrJob?.cancel()

        // Schedule new OCR with debounce
        pendingOcrJob = scope.launch {
            delay(DEBOUNCE_DELAY_MS)

            // Get bitmap from provider
            val bitmap = bitmapProvider?.invoke(pageId, viewport) ?: return@launch

            try {
                val results = recognizeText(bitmap)
                onOcrComplete?.invoke(pageId, results)
            } catch (e: Exception) {
                // Log error but don't crash - OCR is non-critical
                e.printStackTrace()
            } finally {
                bitmap.recycle()
            }
        }
    }

    override fun cancelPendingOcr() {
        pendingOcrJob?.cancel()
        pendingOcrJob = null
    }

    override fun release() {
        cancelPendingOcr()
        scope.cancel()
        textRecognizer.close()
    }
}
