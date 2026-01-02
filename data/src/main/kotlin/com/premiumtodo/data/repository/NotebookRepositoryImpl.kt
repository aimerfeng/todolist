package com.premiumtodo.data.repository

import com.premiumtodo.data.local.dao.NotebookDao
import com.premiumtodo.data.local.dao.PageDao
import com.premiumtodo.data.mapper.NotebookMapper
import com.premiumtodo.data.mapper.PageMapper
import com.premiumtodo.domain.model.Notebook
import com.premiumtodo.domain.model.Page
import com.premiumtodo.domain.repository.NotebookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of NotebookRepository using Room database.
 */
@Singleton
class NotebookRepositoryImpl @Inject constructor(
    private val notebookDao: NotebookDao,
    private val pageDao: PageDao
) : NotebookRepository {

    // Notebook operations

    override fun getAllNotebooks(): Flow<List<Notebook>> {
        return notebookDao.getAllNotebooks().map { entities ->
            entities.map { NotebookMapper.toDomain(it) }
        }
    }

    override suspend fun getNotebookById(notebookId: String): Notebook? {
        return notebookDao.getNotebookById(notebookId)?.let { NotebookMapper.toDomain(it) }
    }

    override suspend fun insertNotebook(notebook: Notebook) {
        notebookDao.insertNotebook(NotebookMapper.toEntity(notebook))
    }

    override suspend fun updateNotebook(notebook: Notebook) {
        notebookDao.updateNotebook(NotebookMapper.toEntity(notebook))
    }

    override suspend fun deleteNotebook(notebookId: String) {
        notebookDao.deleteNotebookById(notebookId)
    }

    // Page operations

    override fun getPagesByNotebook(notebookId: String): Flow<List<Page>> {
        return pageDao.getPagesByNotebook(notebookId).map { entities ->
            entities.map { PageMapper.toDomain(it) }
        }
    }

    override suspend fun getPageById(pageId: String): Page? {
        return pageDao.getPageById(pageId)?.let { PageMapper.toDomain(it) }
    }

    override suspend fun insertPage(page: Page) {
        pageDao.insertPage(PageMapper.toEntity(page))
    }

    override suspend fun updatePage(page: Page) {
        pageDao.updatePage(PageMapper.toEntity(page))
    }

    override suspend fun deletePage(pageId: String) {
        pageDao.deletePageById(pageId)
    }

    override suspend fun reorderPages(notebookId: String, pageIds: List<String>) {
        pageIds.forEachIndexed { index, pageId ->
            pageDao.updatePageOrder(pageId, index)
        }
    }

    override suspend fun getNextPageOrderIndex(notebookId: String): Int {
        return (pageDao.getMaxOrderIndex(notebookId) ?: -1) + 1
    }
}
