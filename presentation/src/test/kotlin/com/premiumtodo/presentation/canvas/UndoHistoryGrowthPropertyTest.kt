package com.premiumtodo.presentation.canvas

import com.premiumtodo.domain.canvas.CanvasOperation
import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.StrokePoint
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import java.util.UUID

/**
 * Property-based test for undo history growth.
 * 
 * **Feature: premium-todo-app, Property 17: Undo History Growth**
 * **Validates: Requirements 13.1**
 * 
 * Property: For any sequence of N stroke additions, the undo history SHALL contain 
 * exactly N entries, and calling undo() N times SHALL restore the canvas to empty state.
 */
class UndoHistoryGrowthPropertyTest : FunSpec({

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

    test("Property 17: Undo history contains exactly N entries after N stroke additions") {
        checkAll(100, Arb.int(1, 50)) { n ->
            val undoRedoManager = UndoRedoManager()

            // Add N strokes
            repeat(n) { i ->
                val stroke = createTestStroke("stroke-$i")
                undoRedoManager.recordAddStroke(stroke)
            }

            // Verify undo count equals N
            undoRedoManager.getUndoCount() shouldBe n
            undoRedoManager.canUndo() shouldBe true
            undoRedoManager.canRedo() shouldBe false
        }
    }

    test("Property 17: Calling undo() N times after N additions results in empty undo stack") {
        checkAll(100, Arb.int(1, 50)) { n ->
            val undoRedoManager = UndoRedoManager()

            // Add N strokes
            repeat(n) { i ->
                val stroke = createTestStroke("stroke-$i")
                undoRedoManager.recordAddStroke(stroke)
            }

            // Undo N times
            repeat(n) {
                val result = undoRedoManager.undo()
                result shouldBe CanvasOperation.AddStroke::class.java.let { true }
            }

            // Verify undo stack is empty
            undoRedoManager.getUndoCount() shouldBe 0
            undoRedoManager.canUndo() shouldBe false
            
            // Verify redo stack has N entries
            undoRedoManager.getRedoCount() shouldBe n
            undoRedoManager.canRedo() shouldBe true
        }
    }

    test("Property 17: Undo followed by redo restores the operation") {
        checkAll(100, Arb.int(1, 30)) { n ->
            val undoRedoManager = UndoRedoManager()
            val strokes = mutableListOf<Stroke>()

            // Add N strokes
            repeat(n) { i ->
                val stroke = createTestStroke("stroke-$i")
                strokes.add(stroke)
                undoRedoManager.recordAddStroke(stroke)
            }

            // Undo all
            repeat(n) {
                undoRedoManager.undo()
            }

            // Redo all
            repeat(n) {
                undoRedoManager.redo()
            }

            // Verify we're back to original state
            undoRedoManager.getUndoCount() shouldBe n
            undoRedoManager.getRedoCount() shouldBe 0
        }
    }

    test("Property 17: New operation after undo clears redo stack") {
        checkAll(100, Arb.int(2, 20)) { n ->
            val undoRedoManager = UndoRedoManager()

            // Add N strokes
            repeat(n) { i ->
                val stroke = createTestStroke("stroke-$i")
                undoRedoManager.recordAddStroke(stroke)
            }

            // Undo half
            val undoCount = n / 2
            repeat(undoCount) {
                undoRedoManager.undo()
            }

            // Verify redo stack has entries
            undoRedoManager.getRedoCount() shouldBe undoCount

            // Add a new stroke
            val newStroke = createTestStroke("new-stroke")
            undoRedoManager.recordAddStroke(newStroke)

            // Verify redo stack is cleared
            undoRedoManager.getRedoCount() shouldBe 0
            undoRedoManager.canRedo() shouldBe false
        }
    }

    test("Property 17: Clear history removes all entries") {
        checkAll(100, Arb.int(1, 50)) { n ->
            val undoRedoManager = UndoRedoManager()

            // Add N strokes
            repeat(n) { i ->
                val stroke = createTestStroke("stroke-$i")
                undoRedoManager.recordAddStroke(stroke)
            }

            // Undo some
            repeat(n / 2) {
                undoRedoManager.undo()
            }

            // Clear history
            undoRedoManager.clear()

            // Verify both stacks are empty
            undoRedoManager.getUndoCount() shouldBe 0
            undoRedoManager.getRedoCount() shouldBe 0
            undoRedoManager.canUndo() shouldBe false
            undoRedoManager.canRedo() shouldBe false
        }
    }

    test("Property 17: Undo returns null when stack is empty") {
        val undoRedoManager = UndoRedoManager()

        // Try to undo with empty stack
        val result = undoRedoManager.undo()
        result shouldBe null
        undoRedoManager.canUndo() shouldBe false
    }

    test("Property 17: Redo returns null when stack is empty") {
        val undoRedoManager = UndoRedoManager()

        // Add and don't undo
        val stroke = createTestStroke()
        undoRedoManager.recordAddStroke(stroke)

        // Try to redo without undoing
        val result = undoRedoManager.redo()
        result shouldBe null
        undoRedoManager.canRedo() shouldBe false
    }

    test("Property 17: Mixed add and remove operations maintain correct history") {
        checkAll(100, Arb.int(2, 20)) { n ->
            val undoRedoManager = UndoRedoManager()
            var operationCount = 0

            // Add strokes
            repeat(n) { i ->
                val stroke = createTestStroke("stroke-$i")
                undoRedoManager.recordAddStroke(stroke)
                operationCount++
            }

            // Remove some strokes
            val removeCount = n / 2
            repeat(removeCount) { i ->
                val stroke = createTestStroke("stroke-$i")
                undoRedoManager.recordRemoveStroke(stroke)
                operationCount++
            }

            // Verify total operation count
            undoRedoManager.getUndoCount() shouldBe operationCount
        }
    }
})
