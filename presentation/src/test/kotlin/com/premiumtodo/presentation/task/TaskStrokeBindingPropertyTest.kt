package com.premiumtodo.presentation.task

import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.PointF
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.StrokePoint
import com.premiumtodo.domain.model.Task
import com.premiumtodo.domain.repository.StrokeRepository
import com.premiumtodo.domain.repository.TaskRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import java.util.UUID

/**
 * Property-based test for task stroke binding.
 * 
 * **Feature: premium-todo-app, Property 9: Task Stroke Binding**
 * **Validates: Requirements 7.4**
 * 
 * Property: For any recognized checkbox, the Task created SHALL reference the checkbox 
 * stroke ID and all subsequent stroke IDs on the same line as description strokes.
 */
class TaskStrokeBindingPropertyTest : FunSpec({

    /**
     * Helper function to create a test stroke.
     */
    fun createTestStroke(id: String = UUID.randomUUID().toString()): Stroke {
        val points = listOf(
            StrokePoint(0f, 0f, 0.5f, 0f, 0f, System.currentTimeMillis()),
            StrokePoint(10f, 10f, 0.5f, 0f, 0f, System.currentTimeMillis())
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
     * Helper to generate a list of unique stroke IDs.
     */
    fun generateStrokeIds(count: Int): List<String> {
        return (0 until count).map { "stroke-$it-${UUID.randomUUID()}" }
    }

    test("Property 9: Task created from handwriting SHALL reference the checkbox stroke ID") {
        checkAll(100, Arb.string(10, 20)) { checkboxStrokeId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val taskSlot = slot<Task>()
            coEvery { taskRepository.insertTask(capture(taskSlot)) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                val task = taskManager.createTaskFromHandwriting(
                    checkboxStrokeId = checkboxStrokeId,
                    descriptionStrokeIds = emptyList(),
                    canvasPosition = PointF(100f, 100f),
                    notebookId = "notebook-1",
                    pageId = "page-1"
                )
                
                // Verify the task references the checkbox stroke ID
                task.checkboxStrokeId shouldBe checkboxStrokeId
                taskSlot.captured.checkboxStrokeId shouldBe checkboxStrokeId
            }
        }
    }

    test("Property 9: Task created from handwriting SHALL reference all description stroke IDs") {
        checkAll(100, Arb.int(0, 10)) { descriptionCount ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val taskSlot = slot<Task>()
            coEvery { taskRepository.insertTask(capture(taskSlot)) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            val checkboxStrokeId = "checkbox-${UUID.randomUUID()}"
            val descriptionStrokeIds = generateStrokeIds(descriptionCount)
            
            runTest {
                val task = taskManager.createTaskFromHandwriting(
                    checkboxStrokeId = checkboxStrokeId,
                    descriptionStrokeIds = descriptionStrokeIds,
                    canvasPosition = PointF(100f, 100f),
                    notebookId = "notebook-1",
                    pageId = "page-1"
                )
                
                // Verify the task references all description stroke IDs
                task.descriptionStrokeIds shouldBe descriptionStrokeIds
                task.descriptionStrokeIds.size shouldBe descriptionCount
                
                if (descriptionCount > 0) {
                    task.descriptionStrokeIds shouldContainAll descriptionStrokeIds
                }
                
                taskSlot.captured.descriptionStrokeIds shouldBe descriptionStrokeIds
            }
        }
    }

    test("Property 9: Task stroke binding preserves order of description strokes") {
        checkAll(100, Arb.int(2, 10)) { descriptionCount ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val taskSlot = slot<Task>()
            coEvery { taskRepository.insertTask(capture(taskSlot)) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            val checkboxStrokeId = "checkbox-${UUID.randomUUID()}"
            val descriptionStrokeIds = generateStrokeIds(descriptionCount)
            
            runTest {
                val task = taskManager.createTaskFromHandwriting(
                    checkboxStrokeId = checkboxStrokeId,
                    descriptionStrokeIds = descriptionStrokeIds,
                    canvasPosition = PointF(100f, 100f),
                    notebookId = "notebook-1",
                    pageId = "page-1"
                )
                
                // Verify the order is preserved
                for (i in descriptionStrokeIds.indices) {
                    task.descriptionStrokeIds[i] shouldBe descriptionStrokeIds[i]
                }
            }
        }
    }

    test("Property 9: Task created SHALL have unique ID") {
        checkAll(100, Arb.int(1, 5)) { taskCount ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val capturedTasks = mutableListOf<Task>()
            coEvery { taskRepository.insertTask(capture(capturedTasks)) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                val createdTasks = mutableListOf<Task>()
                
                repeat(taskCount) { i ->
                    val task = taskManager.createTaskFromHandwriting(
                        checkboxStrokeId = "checkbox-$i",
                        descriptionStrokeIds = listOf("desc-$i"),
                        canvasPosition = PointF(100f * i, 100f),
                        notebookId = "notebook-1",
                        pageId = "page-1"
                    )
                    createdTasks.add(task)
                }
                
                // Verify all task IDs are unique
                val uniqueIds = createdTasks.map { it.id }.toSet()
                uniqueIds.size shouldBe taskCount
            }
        }
    }

    test("Property 9: Task created SHALL store canvas position") {
        checkAll(100, Arb.int(0, 1000), Arb.int(0, 2000)) { x, y ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val taskSlot = slot<Task>()
            coEvery { taskRepository.insertTask(capture(taskSlot)) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            val canvasPosition = PointF(x.toFloat(), y.toFloat())
            
            runTest {
                val task = taskManager.createTaskFromHandwriting(
                    checkboxStrokeId = "checkbox-1",
                    descriptionStrokeIds = listOf("desc-1"),
                    canvasPosition = canvasPosition,
                    notebookId = "notebook-1",
                    pageId = "page-1"
                )
                
                // Verify canvas position is stored
                task.canvasPosition.x shouldBe x.toFloat()
                task.canvasPosition.y shouldBe y.toFloat()
            }
        }
    }

    test("Property 9: Task created SHALL be associated with correct notebook and page") {
        checkAll(100, Arb.string(5, 15), Arb.string(5, 15)) { notebookId, pageId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            val taskSlot = slot<Task>()
            coEvery { taskRepository.insertTask(capture(taskSlot)) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                val task = taskManager.createTaskFromHandwriting(
                    checkboxStrokeId = "checkbox-1",
                    descriptionStrokeIds = listOf("desc-1"),
                    canvasPosition = PointF(100f, 100f),
                    notebookId = notebookId,
                    pageId = pageId
                )
                
                // Verify notebook and page association
                task.notebookId shouldBe notebookId
                task.pageId shouldBe pageId
                taskSlot.captured.notebookId shouldBe notebookId
                taskSlot.captured.pageId shouldBe pageId
            }
        }
    }

    test("Property 9: Newly created task SHALL be incomplete") {
        checkAll(100, Arb.string(5, 15)) { checkboxStrokeId ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            coEvery { taskRepository.insertTask(any()) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            runTest {
                val task = taskManager.createTaskFromHandwriting(
                    checkboxStrokeId = checkboxStrokeId,
                    descriptionStrokeIds = listOf("desc-1"),
                    canvasPosition = PointF(100f, 100f),
                    notebookId = "notebook-1",
                    pageId = "page-1"
                )
                
                // Verify task is not completed
                task.isCompleted shouldBe false
                task.completedAt shouldBe null
            }
        }
    }

    test("Property 9: Task is persisted to repository") {
        checkAll(100, Arb.int(0, 5)) { descriptionCount ->
            val taskRepository = mockk<TaskRepository>(relaxed = true)
            val strokeRepository = mockk<StrokeRepository>(relaxed = true)
            
            coEvery { taskRepository.insertTask(any()) } returns Unit
            coEvery { taskRepository.getAllTasks() } returns flowOf(emptyList())
            
            val taskManager = TaskManagerImpl(taskRepository, strokeRepository)
            
            val checkboxStrokeId = "checkbox-${UUID.randomUUID()}"
            val descriptionStrokeIds = generateStrokeIds(descriptionCount)
            
            runTest {
                taskManager.createTaskFromHandwriting(
                    checkboxStrokeId = checkboxStrokeId,
                    descriptionStrokeIds = descriptionStrokeIds,
                    canvasPosition = PointF(100f, 100f),
                    notebookId = "notebook-1",
                    pageId = "page-1"
                )
                
                // Verify task was inserted into repository
                coVerify(exactly = 1) { taskRepository.insertTask(any()) }
            }
        }
    }
})
