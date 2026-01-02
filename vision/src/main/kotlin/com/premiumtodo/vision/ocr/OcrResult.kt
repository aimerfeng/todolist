package com.premiumtodo.vision.ocr

import com.premiumtodo.domain.model.BoundingBox

/**
 * Represents a single OCR recognition result.
 *
 * @property text The recognized text
 * @property boundingBox The bounding box of the recognized text in canvas coordinates
 * @property confidence Recognition confidence score (0.0 - 1.0)
 * @property strokeIds List of stroke IDs that correspond to this text
 */
data class OcrResult(
    val text: String,
    val boundingBox: BoundingBox,
    val confidence: Float,
    val strokeIds: List<String>
)
