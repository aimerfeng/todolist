package com.premiumtodo.vision.search

import com.premiumtodo.data.local.dao.OcrDao
import com.premiumtodo.data.local.dao.PageDao
import com.premiumtodo.data.local.entity.OcrContentEntity
import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.vision.ocr.OcrResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of SearchIndexer using Room FTS4.
 *
 * Features:
 * - Indexes OCR results with spatial information
 * - Supports full-text search with FTS4 syntax
 * - Maintains referential integrity with pages
 */
@Singleton
class SearchIndexerImpl @Inject constructor(
    private val ocrDao: OcrDao,
    private val pageDao: PageDao
) : SearchIndexer {

    override suspend fun indexOcrResults(
        pageId: String,
        notebookId: String,
        results: List<OcrResult>
    ) = withContext(Dispatchers.IO) {
        // Remove existing index for this page
        ocrDao.deleteOcrContentByPage(pageId)

        // Convert OCR results to entities
        val entities = results.map { result ->
            OcrContentEntity(
                id = UUID.randomUUID().toString(),
                pageId = pageId,
                text = result.text,
                minX = result.boundingBox.minX,
                minY = result.boundingBox.minY,
                maxX = result.boundingBox.maxX,
                maxY = result.boundingBox.maxY,
                strokeIdsJson = result.strokeIds.joinToString(","),
                confidence = result.confidence,
                createdAt = System.currentTimeMillis()
            )
        }

        // Insert new content (FTS index is updated automatically)
        if (entities.isNotEmpty()) {
            ocrDao.insertOcrContent(entities)
        }
    }

    override suspend fun search(query: String): List<SearchResult> = withContext(Dispatchers.IO) {
        if (query.isBlank()) {
            return@withContext emptyList()
        }

        // Sanitize query for FTS4
        val sanitizedQuery = sanitizeQuery(query)
        if (sanitizedQuery.isBlank()) {
            return@withContext emptyList()
        }

        val entities = ocrDao.search(sanitizedQuery)

        // Map entities to search results with notebook info
        entities.mapNotNull { entity ->
            val page = pageDao.getPageById(entity.pageId)
            if (page != null) {
                SearchResult(
                    id = entity.id,
                    pageId = entity.pageId,
                    notebookId = page.notebookId,
                    matchedText = entity.text,
                    boundingBox = BoundingBox(
                        minX = entity.minX,
                        minY = entity.minY,
                        maxX = entity.maxX,
                        maxY = entity.maxY
                    ),
                    strokeIds = entity.strokeIdsJson.split(",").filter { it.isNotBlank() },
                    confidence = entity.confidence
                )
            } else {
                null
            }
        }
    }

    override suspend fun removeIndex(pageId: String) = withContext(Dispatchers.IO) {
        ocrDao.deleteOcrContentByPage(pageId)
    }

    override suspend fun getIndexedContent(pageId: String): List<SearchResult> = 
        withContext(Dispatchers.IO) {
            val entities = ocrDao.getOcrContentByPage(pageId)
            val page = pageDao.getPageById(pageId)

            entities.map { entity ->
                SearchResult(
                    id = entity.id,
                    pageId = entity.pageId,
                    notebookId = page?.notebookId ?: "",
                    matchedText = entity.text,
                    boundingBox = BoundingBox(
                        minX = entity.minX,
                        minY = entity.minY,
                        maxX = entity.maxX,
                        maxY = entity.maxY
                    ),
                    strokeIds = entity.strokeIdsJson.split(",").filter { it.isNotBlank() },
                    confidence = entity.confidence
                )
            }
        }

    /**
     * Sanitizes a search query for FTS4.
     * - Escapes special characters
     * - Adds wildcard suffix for partial matching
     */
    private fun sanitizeQuery(query: String): String {
        // Remove FTS special characters that could cause issues
        val cleaned = query
            .replace("\"", "")
            .replace("'", "")
            .replace("(", "")
            .replace(")", "")
            .replace("*", "")
            .replace(":", "")
            .trim()

        // Add wildcard for partial matching
        return if (cleaned.isNotBlank()) {
            cleaned.split("\\s+".toRegex())
                .filter { it.isNotBlank() }
                .joinToString(" ") { "$it*" }
        } else {
            ""
        }
    }
}
