package com.premiumtodo.domain.task

import com.premiumtodo.domain.model.PointF
import com.premiumtodo.domain.model.Task
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Interface for managing tasks created from handwriting recognition.
 * 
 * Requirements: 7.4, 8.2
 */
interface TaskManager {
    /**
     * Flow of all tasks.
     */
    val tasks: Flow<List<Task>>
    
    /**
     * Creates a task from handwriting recognition.
     * 
     * @param checkboxStrokeId ID of the stroke that forms the checkbox
     * @param descriptionStrokeIds IDs of strokes that form the task description
     * @param canvasPosition Position of the task on the canvas
     * @param notebookId ID of the notebook containing the task
     * @param pageId ID of the page containing the task
     * @return The created task
     * 
     * Requirements: 7.4
     */
    suspend fun createTaskFromHandwriting(
        checkboxStrokeId: String,
        descriptionStrokeIds: List<String>,
        canvasPosition: PointF,
        notebookId: String,
        pageId: String
    ): Task
    
    /**
     * Marks a task as completed.
     * 
     * @param taskId ID of the task to complete
     * 
     * Requirements: 8.2
     */
    suspend fun completeTask(taskId: String)
    
    /**
     * Marks a task as not completed.
     * 
     * @param taskId ID of the task to uncomplete
     */
    suspend fun uncompleteTask(taskId: String)
    
    /**
     * Marks a task as important.
     * 
     * @param taskId ID of the task
     * @param important Whether the task is important
     */
    suspend fun markImportant(taskId: String, important: Boolean)
    
    /**
     * Moves a task to tomorrow.
     * 
     * @param taskId ID of the task to move
     */
    suspend fun moveToTomorrow(taskId: String)
    
    /**
     * Deletes a task.
     * 
     * @param taskId ID of the task to delete
     */
    suspend fun deleteTask(taskId: String)
    
    /**
     * Gets a task by ID.
     * 
     * @param taskId ID of the task
     * @return The task, or null if not found
     */
    suspend fun getTaskById(taskId: String): Task?
    
    /**
     * Gets tasks for a specific page.
     * 
     * @param pageId ID of the page
     * @return Flow of tasks on the page
     */
    fun getTasksByPage(pageId: String): Flow<List<Task>>
    
    /**
     * Handles strikethrough recognition to complete a task.
     * 
     * @param taskId ID of the task to complete via strikethrough
     * @param strikethroughStrokeId ID of the strikethrough stroke (preserved as decoration)
     * 
     * Requirements: 8.2, 8.6
     */
    suspend fun completeTaskWithStrikethrough(taskId: String, strikethroughStrokeId: String)
}
