package com.premiumtodo.data.mapper

import com.premiumtodo.data.local.entity.PageEntity
import com.premiumtodo.domain.model.Page
import com.premiumtodo.domain.model.PaperType

/**
 * Mapper for converting between Page domain model and PageEntity.
 */
object PageMapper {

    /**
     * Converts a PageEntity to a domain Page.
     */
    fun toDomain(entity: PageEntity): Page {
        return Page(
            id = entity.id,
            notebookId = entity.notebookId,
            paperType = PaperType.valueOf(entity.paperType),
            orderIndex = entity.orderIndex,
            thumbnailPath = entity.thumbnailPath,
            createdAt = entity.createdAt
        )
    }

    /**
     * Converts a domain Page to a PageEntity.
     */
    fun toEntity(page: Page): PageEntity {
        return PageEntity(
            id = page.id,
            notebookId = page.notebookId,
            paperType = page.paperType.name,
            orderIndex = page.orderIndex,
            thumbnailPath = page.thumbnailPath,
            createdAt = page.createdAt
        )
    }
}
