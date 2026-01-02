package com.premiumtodo.domain.repository

import com.premiumtodo.domain.model.Task
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Repository interface for task data operations.
 */
interface TaskRepository {
    /**
     * Get all tasks.
     */
    fun getAllTasks(): Flow<List<Task>>

    /**
     * Get tasks for a specific page.
     */
    fun getTasksByPage(pageId: String): Flow<List<Task>>

    /**
     * Get tasks for a specific notebook.
     */
    fun getTasksByNotebook(notebookId: String): Flow<List<Task>>

    /**
     * Get tasks by completion status.
     */
    fun getTasksByCompletion(isCompleted: Boolean): Flow<List<Task>>

    /**
     * Get tasks by due date.
     */
    fun getTasksByDueDate(dueDate: LocalDate): Flow<List<Task>>

    /**
     * Get important tasks.
     */
    fun getImportantTasks(): Flow<List<Task>>

    /**
     * Get a single task by ID.
     */
    suspend fun getTaskById(taskId: String): Task?

    /**
     * Insert a new task.
     */
    suspend fun insertTask(task: Task)

    /**
     * Update an existing task.
     */
    suspend fun updateTask(task: Task)

    /**
     * Delete a task by ID.
     */
    suspend fun deleteTask(taskId: String)

    /**
     * Delete all tasks for a page.
     */
    suspend fun deleteTasksByPage(pageId: String)
}
