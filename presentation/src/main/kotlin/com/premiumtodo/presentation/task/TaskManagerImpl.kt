package com.premiumtodo.presentation.task

import com.premiumtodo.domain.model.PointF
import com.premiumtodo.domain.model.Task
import com.premiumtodo.domain.repository.StrokeRepository
import com.premiumtodo.domain.repository.TaskRepository
import com.premiumtodo.domain.task.TaskManager
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of TaskManager that manages tasks created from handwriting.
 * 
 * Requirements: 7.4, 8.2
 */
@Singleton
class TaskManagerImpl @Inject constructor(
    private val taskRepository: TaskRepository,
    private val strokeRepository: StrokeRepository
) : TaskManager {
    
    override val tasks: Flow<List<Task>>
        get() = taskRepository.getAllTasks()
    
    /**
     * Creates a task from handwriting recognition.
     * The checkbox stroke ID and description stroke IDs are bound to the task.
     * 
     * Requirements: 7.4 - The handwritten text following the checkbox SHALL be bound as the task description
     */
    override suspend fun createTaskFromHandwriting(
        checkboxStrokeId: String,
        descriptionStrokeIds: List<String>,
        canvasPosition: PointF,
        notebookId: String,
        pageId: String
    ): Task {
        val task = Task(
            id = UUID.randomUUID().toString(),
            checkboxStrokeId = checkboxStrokeId,
            descriptionStrokeIds = descriptionStrokeIds,
            canvasPosition = canvasPosition,
            isCompleted = false,
            isImportant = false,
            dueDate = null,
            createdAt = Instant.now(),
            completedAt = null,
            notebookId = notebookId,
            pageId = pageId
        )
        
        taskRepository.insertTask(task)
        return task
    }
    
    /**
     * Marks a task as completed.
     * 
     * Requirements: 8.2 - WHEN strikethrough is recognized, THE Task_Manager SHALL mark the task as complete
     */
    override suspend fun completeTask(taskId: String) {
        val task = taskRepository.getTaskById(taskId) ?: return
        
        val completedTask = task.copy(
            isCompleted = true,
            completedAt = Instant.now()
        )
        
        taskRepository.updateTask(completedTask)
    }
    
    /**
     * Marks a task as not completed.
     */
    override suspend fun uncompleteTask(taskId: String) {
        val task = taskRepository.getTaskById(taskId) ?: return
        
        val uncompletedTask = task.copy(
            isCompleted = false,
            completedAt = null
        )
        
        taskRepository.updateTask(uncompletedTask)
    }
    
    /**
     * Marks a task as important.
     */
    override suspend fun markImportant(taskId: String, important: Boolean) {
        val task = taskRepository.getTaskById(taskId) ?: return
        
        val updatedTask = task.copy(isImportant = important)
        
        taskRepository.updateTask(updatedTask)
    }
    
    /**
     * Moves a task to tomorrow.
     */
    override suspend fun moveToTomorrow(taskId: String) {
        val task = taskRepository.getTaskById(taskId) ?: return
        
        val tomorrow = LocalDate.now().plusDays(1)
        val updatedTask = task.copy(dueDate = tomorrow)
        
        taskRepository.updateTask(updatedTask)
    }
    
    /**
     * Deletes a task.
     */
    override suspend fun deleteTask(taskId: String) {
        taskRepository.deleteTask(taskId)
    }
    
    /**
     * Gets a task by ID.
     */
    override suspend fun getTaskById(taskId: String): Task? {
        return taskRepository.getTaskById(taskId)
    }
    
    /**
     * Gets tasks for a specific page.
     */
    override fun getTasksByPage(pageId: String): Flow<List<Task>> {
        return taskRepository.getTasksByPage(pageId)
    }
    
    /**
     * Handles strikethrough recognition to complete a task.
     * The strikethrough stroke is preserved as visual decoration.
     * 
     * Requirements: 8.2 - WHEN strikethrough is recognized, THE Task_Manager SHALL mark the task as complete
     * Requirements: 8.6 - THE strikethrough line SHALL be preserved as visual decoration on completed tasks
     */
    override suspend fun completeTaskWithStrikethrough(taskId: String, strikethroughStrokeId: String) {
        // Complete the task
        completeTask(taskId)
        
        // The strikethrough stroke is NOT deleted - it remains in the canvas
        // as visual decoration per requirement 8.6
        // The stroke is already in the StrokeRepository and will be rendered
    }
}
