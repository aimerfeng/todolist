package com.premiumtodo.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.premiumtodo.data.local.entity.PageEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for page operations.
 */
@Dao
interface PageDao {

    @Query("SELECT * FROM pages WHERE notebookId = :notebookId ORDER BY orderIndex ASC")
    fun getPagesByNotebook(notebookId: String): Flow<List<PageEntity>>

    @Query("SELECT * FROM pages WHERE id = :id")
    suspend fun getPageById(id: String): PageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPage(page: PageEntity)

    @Update
    suspend fun updatePage(page: PageEntity)

    @Delete
    suspend fun deletePage(page: PageEntity)

    @Query("DELETE FROM pages WHERE id = :id")
    suspend fun deletePageById(id: String)

    @Query("SELECT MAX(orderIndex) FROM pages WHERE notebookId = :notebookId")
    suspend fun getMaxOrderIndex(notebookId: String): Int?

    @Query("UPDATE pages SET orderIndex = :orderIndex WHERE id = :pageId")
    suspend fun updatePageOrder(pageId: String, orderIndex: Int)
}
