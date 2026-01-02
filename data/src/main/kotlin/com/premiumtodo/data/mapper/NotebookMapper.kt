package com.premiumtodo.data.mapper

import com.premiumtodo.data.local.entity.NotebookEntity
import com.premiumtodo.domain.model.Notebook

/**
 * Mapper for converting between Notebook domain model and NotebookEntity.
 */
object NotebookMapper {

    /**
     * Converts a NotebookEntity to a domain Notebook.
     */
    fun toDomain(entity: NotebookEntity): Notebook {
        return Notebook(
            id = entity.id,
            name = entity.name,
            coverColor = entity.coverColor,
            createdAt = entity.createdAt
        )
    }

    /**
     * Converts a domain Notebook to a NotebookEntity.
     */
    fun toEntity(notebook: Notebook): NotebookEntity {
        return NotebookEntity(
            id = notebook.id,
            name = notebook.name,
            coverColor = notebook.coverColor,
            createdAt = notebook.createdAt
        )
    }
}
