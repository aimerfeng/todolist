package com.premiumtodo.presentation.task

import com.premiumtodo.domain.model.PointF
import com.premiumtodo.domain.model.Task
import com.premiumtodo.domain.repository.StrokeRepository
import com.premiumtodo.domain.repository.TaskRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import java.time.Instant
import java.util.UUID

/**
 * Property-based test for strikethrough task completion.
 * 
 * **Feature: premium-todo-app, Property 12: Strikethrough Task Completion**
 * **Validates: Requirements 8.2**
 * 
 * Property: For any recognized strikethrough over a task, the Task_Manager 
 * SHALL mark that task as completed (isCompleted = true).
 */
class StrikethroughTaskCompletionPropertyTest : FunSpec({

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

    test("Property 12: Strikethrough recognition SHALL mark task as completed") {
        checkAll(100, Arb.string(10, 20)) { taskId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val originalTask = createTestTask(id = taskId, isCompleted = false)
            val taskSlot = slot<Task>()
            
            coEvery { taskRepository.getTaskById(taskId) } returns originalTask
            coEvery { taskRepository.updateTask(capture(taskSlot)) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                // Simulate strikethrough recognition completing the task
                taskManager.completeTask(taskId)
                
                // Verify task is marked as completed
                taskSlot.captured.isCompleted shouldBe true
                taskSlot.captured.id shouldBe taskId
            }
        }
    }

    test("Property 12: Completed task SHALL have completedAt timestamp set") {
        checkAll(100, Arb.string(10, 20)) { taskId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val originalTask = createTestTask(id = taskId, isCompleted = false)
            val taskSlot = slot<Task>()
            
            coEvery { taskRepository.getTaskById(taskId) } returns originalTask
            coEvery { taskRepository.updateTask(capture(taskSlot)) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                taskManager.completeTask(taskId)
                
                // Verify completedAt is set
                taskSlot.captured.completedAt shouldNotBe null
            }
        }
    }

    test("Property 12: completeTaskWithStrikethrough SHALL mark task as completed") {
        checkAll(100, Arb.string(10, 20), Arb.string(10, 20)) { taskId, strikethroughStrokeId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val originalTask = createTestTask(id = taskId, isCompleted = false)
            val taskSlot = slot<Task>()
            
            coEvery { taskRepository.getTaskById(taskId) } returns originalTask
            coEvery { taskRepository.updateTask(capture(taskSlot)) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                // Complete task via strikethrough
                taskManager.completeTaskWithStrikethrough(taskId, strikethroughStrokeId)
                
                // Verify task is marked as completed
                taskSlot.captured.isCompleted shouldBe true
            }
        }
    }

    test("Property 12: Completing already completed task SHALL keep it completed") {
        checkAll(100, Arb.string(10, 20)) { taskId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val completedAt = Instant.now().minusSeconds(3600)
            val alreadyCompletedTask = createTestTask(id = taskId, isCompleted = true).copy(
                completedAt = completedAt
            )
            val taskSlot = slot<Task>()
            
            coEvery { taskRepository.getTaskById(taskId) } returns alreadyCompletedTask
            coEvery { taskRepository.updateTask(capture(taskSlot)) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                taskManager.completeTask(taskId)
                
                // Verify task remains completed
                taskSlot.captured.isCompleted shouldBe true
            }
        }
    }

    test("Property 12: Completing non-existent task SHALL not throw exception") {
        checkAll(100, Arb.string(10, 20)) { taskId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            coEvery { taskRepository.getTaskById(taskId) } returns null
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                // Should not throw exception
                taskManager.completeTask(taskId)
                
                // Verify updateTask was not called
                coVerify(exactly = 0) { taskRepository.updateTask(any()) }
            }
        }
    }

    test("Property 12: Task completion SHALL preserve other task properties") {
        checkAll(100, Arb.string(10, 20)) { taskId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val checkboxStrokeId = "checkbox-$taskId"
            val descriptionStrokeIds = listOf("desc-1-$taskId", "desc-2-$taskId")
            val canvasPosition = PointF(150f, 250f)
            val notebookId = "notebook-$taskId"
            val pageId = "page-$taskId"
            
            val originalTask = Task(
                id = taskId,
                checkboxStrokeId = checkboxStrokeId,
                descriptionStrokeIds = descriptionStrokeIds,
                canvasPosition = canvasPosition,
                isCompleted = false,
                isImportant = true,
                dueDate = null,
                createdAt = Instant.now(),
                completedAt = null,
                notebookId = notebookId,
                pageId = pageId
            )
            val taskSlot = slot<Task>()
            
            coEvery { taskRepository.getTaskById(taskId) } returns originalTask
            coEvery { taskRepository.updateTask(capture(taskSlot)) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                taskManager.completeTask(taskId)
                
                // Verify other properties are preserved
                val updatedTask = taskSlot.captured
                updatedTask.checkboxStrokeId shouldBe checkboxStrokeId
                updatedTask.descriptionStrokeIds shouldBe descriptionStrokeIds
                updatedTask.canvasPosition shouldBe canvasPosition
                updatedTask.isImportant shouldBe true
                updatedTask.notebookId shouldBe notebookId
                updatedTask.pageId shouldBe pageId
                updatedTask.createdAt shouldBe originalTask.createdAt
            }
        }
    }

    test("Property 12: Uncompleting task SHALL set isCompleted to false") {
        checkAll(100, Arb.string(10, 20)) { taskId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val completedTask = createTestTask(id = taskId, isCompleted = true).copy(
                completedAt = Instant.now()
            )
            val taskSlot = slot<Task>()
            
            coEvery { taskRepository.getTaskById(taskId) } returns completedTask
            coEvery { taskRepository.updateTask(capture(taskSlot)) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                taskManager.uncompleteTask(taskId)
                
                // Verify task is marked as not completed
                taskSlot.captured.isCompleted shouldBe false
                taskSlot.captured.completedAt shouldBe null
            }
        }
    }

    test("Property 12: Task completion SHALL update repository") {
        checkAll(100, Arb.string(10, 20)) { taskId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val originalTask = createTestTask(id = taskId, isCompleted = false)
            
            coEvery { taskRepository.getTaskById(taskId) } returns originalTask
            coEvery { taskRepository.updateTask(any()) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                taskManager.completeTask(taskId)
                
                // Verify repository was updated
                coVerify(exactly = 1) { taskRepository.updateTask(any()) }
            }
        }
    }
})
