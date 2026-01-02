package com.premiumtodo.vision.search

import com.premiumtodo.vision.ocr.OcrResult

/**
 * Full-text search indexer interface.
 * Uses Room FTS4 for efficient text search on OCR results.
 */
interface SearchIndexer {

    /**
     * Indexes OCR recognition results for a page.
     * Replaces any existing index for the page.
     *
     * @param pageId The page ID
     * @param notebookId The notebook ID containing the page
     * @param results List of OCR results to index
     */
    suspend fun indexOcrResults(pageId: String, notebookId: String, results: List<OcrResult>)

    /**
     * Searches for handwritten content matching the query.
     *
     * @param query Search query (supports FTS4 syntax like "word1 word2" or "word*")
     * @return List of search results ordered by relevance
     */
    suspend fun search(query: String): List<SearchResult>

    /**
     * Removes all indexed content for a page.
     *
     * @param pageId The page ID to remove from index
     */
    suspend fun removeIndex(pageId: String)

    /**
     * Gets all indexed content for a page.
     *
     * @param pageId The page ID
     * @return List of search results for the page
     */
    suspend fun getIndexedContent(pageId: String): List<SearchResult>
}
