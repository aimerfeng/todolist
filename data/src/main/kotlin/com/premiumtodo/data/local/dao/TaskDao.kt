package com.premiumtodo.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.premiumtodo.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for task operations.
 */
@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE pageId = :pageId ORDER BY createdAt ASC")
    fun getTasksByPage(pageId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE notebookId = :notebookId ORDER BY createdAt DESC")
    fun getTasksByNotebook(notebookId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = :isCompleted ORDER BY createdAt DESC")
    fun getTasksByCompletionStatus(isCompleted: Boolean): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isImportant = 1 ORDER BY createdAt DESC")
    fun getImportantTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE dueDate = :dueDate ORDER BY createdAt ASC")
    fun getTasksByDueDate(dueDate: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: String)

    @Query("UPDATE tasks SET isCompleted = :isCompleted, completedAt = :completedAt WHERE id = :id")
    suspend fun updateTaskCompletion(id: String, isCompleted: Boolean, completedAt: Long?)

    @Query("UPDATE tasks SET isImportant = :isImportant WHERE id = :id")
    suspend fun updateTaskImportance(id: String, isImportant: Boolean)

    @Query("UPDATE tasks SET dueDate = :dueDate WHERE id = :id")
    suspend fun updateTaskDueDate(id: String, dueDate: Long?)
}
