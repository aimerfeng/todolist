package com.premiumtodo.domain.repository

import com.premiumtodo.domain.model.Notebook
import com.premiumtodo.domain.model.Page
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for notebook and page data operations.
 */
interface NotebookRepository {
    // Notebook operations
    
    /**
     * Get all notebooks.
     */
    fun getAllNotebooks(): Flow<List<Notebook>>

    /**
     * Get a single notebook by ID.
     */
    suspend fun getNotebookById(notebookId: String): Notebook?

    /**
     * Insert a new notebook.
     */
    suspend fun insertNotebook(notebook: Notebook)

    /**
     * Update an existing notebook.
     */
    suspend fun updateNotebook(notebook: Notebook)

    /**
     * Delete a notebook by ID (cascades to pages and strokes).
     */
    suspend fun deleteNotebook(notebookId: String)

    // Page operations

    /**
     * Get all pages for a notebook.
     */
    fun getPagesByNotebook(notebookId: String): Flow<List<Page>>

    /**
     * Get a single page by ID.
     */
    suspend fun getPageById(pageId: String): Page?

    /**
     * Insert a new page.
     */
    suspend fun insertPage(page: Page)

    /**
     * Update an existing page.
     */
    suspend fun updatePage(page: Page)

    /**
     * Delete a page by ID (cascades to strokes).
     */
    suspend fun deletePage(pageId: String)

    /**
     * Reorder pages within a notebook.
     */
    suspend fun reorderPages(notebookId: String, pageIds: List<String>)

    /**
     * Get the next order index for a new page in a notebook.
     */
    suspend fun getNextPageOrderIndex(notebookId: String): Int
}
