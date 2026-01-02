package com.premiumtodo.vision.search

import com.premiumtodo.domain.model.BoundingBox

/**
 * Represents a search result from the full-text search index.
 *
 * @property id Unique identifier of the OCR content entry
 * @property pageId The page where the text was found
 * @property notebookId The notebook containing the page
 * @property matchedText The text that matched the search query
 * @property boundingBox The location of the text on the canvas
 * @property strokeIds List of stroke IDs associated with this text
 * @property confidence OCR confidence score
 */
data class SearchResult(
    val id: String,
    val pageId: String,
    val notebookId: String,
    val matchedText: String,
    val boundingBox: BoundingBox,
    val strokeIds: List<String>,
    val confidence: Float
)
