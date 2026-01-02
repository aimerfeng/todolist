package com.premiumtodo.presentation.task

import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.PointF
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.StrokePoint
import com.premiumtodo.domain.model.Task
import com.premiumtodo.domain.repository.StrokeRepository
import com.premiumtodo.domain.repository.TaskRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import java.time.Instant
import java.util.UUID

/**
 * Property-based test for strikethrough stroke preservation.
 * 
 * **Feature: premium-todo-app, Property 13: Strikethrough Stroke Preservation**
 * **Validates: Requirements 8.6**
 * 
 * Property: For any strikethrough recognition, the original strikethrough stroke 
 * SHALL remain in the canvas strokes list (not deleted).
 */
class StrikethroughStrokePreservationPropertyTest : FunSpec({

    /**
     * Helper function to create a test stroke.
     */
    fun createTestStroke(id: String = UUID.randomUUID().toString()): Stroke {
        val points = listOf(
            StrokePoint(0f, 0f, 0.5f, 0f, 0f, System.currentTimeMillis()),
            StrokePoint(100f, 0f, 0.5f, 0f, 0f, System.currentTimeMillis())
        )
        return Stroke(
            id = id,
            pageId = "test-page",
            points = points,
            brushId = "fountain-pen",
            color = 0xFF000000.toInt(),
            boundingBox = BoundingBox.fromPoints(points),
            createdAt = System.currentTimeMillis()
        )
    }

    /**
     * Helper function to create a test task.
     */
    fun createTestTask(
        id: String = UUID.randomUUID().toString(),
        isCompleted: Boolean = false
    ): Task {
        return Task(
            id = id,
            checkboxStrokeId = "checkbox-$id",
            descriptionStrokeIds = listOf("desc-$id"),
            canvasPosition = PointF(100f, 100f),
            isCompleted = isCompleted,
            isImportant = false,
            dueDate = null,
            createdAt = Instant.now(),
            completedAt = null,
            notebookId = "notebook-1",
            pageId = "page-1"
        )
    }

    test("Property 13: Strikethrough stroke SHALL NOT be deleted when completing task") {
        checkAll(100, Arb.string(10, 20), Arb.string(10, 20)) { taskId, strikethroughStrokeId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val originalTask = createTestTask(id = taskId, isCompleted = false)
            
            coEvery { taskRepository.getTaskById(taskId) } returns originalTask
            coEvery { taskRepository.updateTask(any()) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                // Complete task via strikethrough
                taskManager.completeTaskWithStrikethrough(taskId, strikethroughStrokeId)
                
                // Verify stroke was NOT deleted from repository
                // The strikethrough stroke should remain as visual decoration
                coVerify(exactly = 0) { strokeRepository.deleteStroke(strikethroughStrokeId) }
            }
        }
    }

    test("Property 13: Strikethrough stroke SHALL remain in canvas after task completion") {
        checkAll(100, Arb.string(10, 20), Arb.string(10, 20)) { taskId, strikethroughStrokeId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val originalTask = createTestTask(id = taskId, isCompleted = false)
            val strikethroughStroke = createTestStroke(id = strikethroughStrokeId)
            
            coEvery { taskRepository.getTaskById(taskId) } returns originalTask
            coEvery { taskRepository.updateTask(any()) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            coEvery { strokeRepository.getStrokeById(strikethroughStrokeId) } returns strikethroughStroke
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                // Complete task via strikethrough
                taskManager.completeTaskWithStrikethrough(taskId, strikethroughStrokeId)
                
                // Verify no stroke deletion operations were performed
                coVerify(exactly = 0) { strokeRepository.deleteStroke(any()) }
                coVerify(exactly = 0) { strokeRepository.deleteStrokesByPage(any()) }
            }
        }
    }

    test("Property 13: Multiple strikethrough completions SHALL preserve all strokes") {
        checkAll(100, Arb.string(5, 10)) { baseId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val taskIds = (1..3).map { "$baseId-task-$it" }
            val strikethroughIds = (1..3).map { "$baseId-strike-$it" }
            
            taskIds.forEach { taskId ->
                val task = createTestTask(id = taskId, isCompleted = false)
                coEvery { taskRepository.getTaskById(taskId) } returns task
            }
            coEvery { taskRepository.updateTask(any()) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                // Complete multiple tasks via strikethrough
                taskIds.zip(strikethroughIds).forEach { (taskId, strikeId) ->
                    taskManager.completeTaskWithStrikethrough(taskId, strikeId)
                }
                
                // Verify no strokes were deleted
                coVerify(exactly = 0) { strokeRepository.deleteStroke(any()) }
            }
        }
    }

    test("Property 13: Completing task without strikethrough SHALL not affect strokes") {
        checkAll(100, Arb.string(10, 20)) { taskId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val originalTask = createTestTask(id = taskId, isCompleted = false)
            
            coEvery { taskRepository.getTaskById(taskId) } returns originalTask
            coEvery { taskRepository.updateTask(any()) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                // Complete task directly (not via strikethrough)
                taskManager.completeTask(taskId)
                
                // Verify no stroke operations were performed
                coVerify(exactly = 0) { strokeRepository.deleteStroke(any()) }
                coVerify(exactly = 0) { strokeRepository.insertStroke(any()) }
            }
        }
    }

    test("Property 13: Strikethrough stroke preservation SHALL work for any stroke ID format") {
        checkAll(100, Arb.string(1, 50)) { strikethroughStrokeId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val taskId = "task-${UUID.randomUUID()}"
            val originalTask = createTestTask(id = taskId, isCompleted = false)
            
            coEvery { taskRepository.getTaskById(taskId) } returns originalTask
            coEvery { taskRepository.updateTask(any()) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                // Complete task via strikethrough with various stroke ID formats
                taskManager.completeTaskWithStrikethrough(taskId, strikethroughStrokeId)
                
                // Verify stroke was NOT deleted regardless of ID format
                coVerify(exactly = 0) { strokeRepository.deleteStroke(strikethroughStrokeId) }
            }
        }
    }

    test("Property 13: Task completion SHALL only update task, not strokes") {
        checkAll(100, Arb.string(10, 20), Arb.string(10, 20)) { taskId, strikethroughStrokeId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val originalTask = createTestTask(id = taskId, isCompleted = false)
            
            coEvery { taskRepository.getTaskById(taskId) } returns originalTask
            coEvery { taskRepository.updateTask(any()) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                taskManager.completeTaskWithStrikethrough(taskId, strikethroughStrokeId)
                
                // Verify task was updated
                coVerify(exactly = 1) { taskRepository.updateTask(any()) }
                
                // Verify no stroke modifications
                coVerify(exactly = 0) { strokeRepository.deleteStroke(any()) }
                coVerify(exactly = 0) { strokeRepository.updateStroke(any()) }
            }
        }
    }

    test("Property 13: Uncompleting task SHALL not affect strikethrough stroke") {
        checkAll(100, Arb.string(10, 20)) { taskId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val completedTask = createTestTask(id = taskId, isCompleted = true).copy(
                completedAt = Instant.now()
            )
            
            coEvery { taskRepository.getTaskById(taskId) } returns completedTask
            coEvery { taskRepository.updateTask(any()) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                // Uncomplete the task
                taskManager.uncompleteTask(taskId)
                
                // Verify no stroke operations were performed
                // The strikethrough stroke should remain even when task is uncompleted
                coVerify(exactly = 0) { strokeRepository.deleteStroke(any()) }
            }
        }
    }
})
