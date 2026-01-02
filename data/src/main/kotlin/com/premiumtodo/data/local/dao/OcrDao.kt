package com.premiumtodo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.premiumtodo.data.local.entity.OcrContentEntity

/**
 * DAO for OCR content and full-text search operations.
 */
@Dao
interface OcrDao {

    /**
     * Inserts OCR content entries.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOcrContent(content: List<OcrContentEntity>)

    /**
     * Inserts a single OCR content entry.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOcrContent(content: OcrContentEntity)

    /**
     * Searches for OCR content using full-text search.
     * Returns content entries that match the search query.
     *
     * @param query The search query (supports FTS4 syntax)
     * @return List of matching OCR content entries
     */
    @Query("""
        SELECT ocr_content.* FROM ocr_content
        JOIN ocr_index ON ocr_content.rowid = ocr_index.rowid
        WHERE ocr_index MATCH :query
        ORDER BY ocr_content.createdAt DESC
    """)
    suspend fun search(query: String): List<OcrContentEntity>

    /**
     * Gets all OCR content for a specific page.
     */
    @Query("SELECT * FROM ocr_content WHERE pageId = :pageId ORDER BY createdAt DESC")
    suspend fun getOcrContentByPage(pageId: String): List<OcrContentEntity>

    /**
     * Deletes all OCR content for a specific page.
     */
    @Query("DELETE FROM ocr_content WHERE pageId = :pageId")
    suspend fun deleteOcrContentByPage(pageId: String)

    /**
     * Deletes a specific OCR content entry.
     */
    @Query("DELETE FROM ocr_content WHERE id = :id")
    suspend fun deleteOcrContent(id: String)

    /**
     * Gets OCR content by ID.
     */
    @Query("SELECT * FROM ocr_content WHERE id = :id")
    suspend fun getOcrContentById(id: String): OcrContentEntity?

    /**
     * Gets all OCR content entries.
     */
    @Query("SELECT * FROM ocr_content ORDER BY createdAt DESC")
    suspend fun getAllOcrContent(): List<OcrContentEntity>
}
