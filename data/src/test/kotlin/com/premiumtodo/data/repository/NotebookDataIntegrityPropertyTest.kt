package com.premiumtodo.data.repository

import com.premiumtodo.data.local.entity.NotebookEntity
import com.premiumtodo.data.local.entity.PageEntity
import com.premiumtodo.data.local.entity.StrokeEntity
import com.premiumtodo.data.mapper.NotebookMapper
import com.premiumtodo.data.mapper.PageMapper
import com.premiumtodo.data.mapper.StrokeMapper
import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.Notebook
import com.premiumtodo.domain.model.Page
import com.premiumtodo.domain.model.PaperType
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.StrokePoint
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.float
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.string
import io.kotest.property.arbitrary.uuid
import io.kotest.property.checkAll

/**
 * Property-based tests for Notebook Data Integrity.
 * 
 * Feature: premium-todo-app, Property 19: Notebook Data Integrity
 * Validates: Requirements 15.1, 15.2, 15.3
 * 
 * For any notebook with pages and strokes, creating, updating, or deleting
 * entities SHALL maintain referential integrity (no orphaned pages or strokes).
 * 
 * Note: This test validates the mapper layer and data model integrity.
 * Full database cascade tests require Android instrumentation tests.
 */
class NotebookDataIntegrityPropertyTest : FunSpec({

    // Create StrokeMapper instance for tests
    val strokeMapper = StrokeMapper()

    // Generator for Notebook
    val notebookArb = Arb.bind(
        Arb.uuid(),
        Arb.string(1..50),
        Arb.int(),
        Arb.long(0L, Long.MAX_VALUE / 2)
    ) { id, name, color, createdAt ->
        Notebook(
            id = id.toString(),
            name = name,
            coverColor = color,
            createdAt = createdAt
        )
    }

    // Generator for Page
    fun pageArb(notebookId: String) = Arb.bind(
        Arb.uuid(),
        Arb.enum<PaperType>(),
        Arb.int(0..100),
        Arb.long(0L, Long.MAX_VALUE / 2)
    ) { id, paperType, orderIndex, createdAt ->
        Page(
            id = id.toString(),
            notebookId = notebookId,
            paperType = paperType,
            orderIndex = orderIndex,
            thumbnailPath = null,
            createdAt = createdAt
        )
    }

    // Generator for StrokePoint
    val strokePointArb = Arb.bind(
        Arb.float(0f, 1000f),
        Arb.float(0f, 2000f),
        Arb.float(0f, 1f),
        Arb.float(-1f, 1f),
        Arb.float(-1f, 1f),
        Arb.long(0L, 1_000_000_000L)
    ) { x, y, pressure, tiltX, tiltY, timestamp ->
        StrokePoint(x, y, pressure, tiltX, tiltY, timestamp)
    }

    // Generator for Stroke
    fun strokeArb(pageId: String) = Arb.bind(
        Arb.uuid(),
        Arb.string(1..20),
        Arb.int(),
        Arb.list(strokePointArb, 1..50),
        Arb.long(0L, Long.MAX_VALUE / 2)
    ) { id, brushId, color, points, createdAt ->
        Stroke(
            id = id.toString(),
            pageId = pageId,
            points = points,
            brushId = brushId,
            color = color,
            boundingBox = BoundingBox.fromPoints(points),
            createdAt = createdAt
        )
    }

    /**
     * Property 19: Notebook entity round-trip preserves all data
     */
    test("Property 19: Notebook entity round-trip preserves all data") {
        checkAll(100, notebookArb) { notebook ->
            // Convert to entity and back
            val entity = NotebookMapper.toEntity(notebook)
            val restored = NotebookMapper.toDomain(entity)
            
            // Verify all fields are preserved
            restored.id shouldBe notebook.id
            restored.name shouldBe notebook.name
            restored.coverColor shouldBe notebook.coverColor
            restored.createdAt shouldBe notebook.createdAt
        }
    }

    /**
     * Property 19: Page entity round-trip preserves all data and notebook reference
     */
    test("Property 19: Page entity round-trip preserves notebook reference") {
        checkAll(100, notebookArb) { notebook ->
            checkAll(10, pageArb(notebook.id)) { page ->
                // Convert to entity and back
                val entity = PageMapper.toEntity(page)
                val restored = PageMapper.toDomain(entity)
                
                // Verify all fields are preserved
                restored.id shouldBe page.id
                restored.notebookId shouldBe page.notebookId
                restored.notebookId shouldBe notebook.id // Referential integrity
                restored.paperType shouldBe page.paperType
                restored.orderIndex shouldBe page.orderIndex
                restored.thumbnailPath shouldBe page.thumbnailPath
                restored.createdAt shouldBe page.createdAt
            }
        }
    }

    /**
     * Property 19: Stroke entity round-trip preserves page reference
     */
    test("Property 19: Stroke entity round-trip preserves page reference") {
        checkAll(100, notebookArb) { notebook ->
            checkAll(10, pageArb(notebook.id)) { page ->
                checkAll(5, strokeArb(page.id)) { stroke ->
                    // Convert to entity and back
                    val entity = strokeMapper.toEntity(stroke)
                    val restored = strokeMapper.toDomain(entity)
                    
                    // Verify page reference is preserved
                    restored.pageId shouldBe stroke.pageId
                    restored.pageId shouldBe page.id // Referential integrity
                    
                    // Verify other fields
                    restored.id shouldBe stroke.id
                    restored.brushId shouldBe stroke.brushId
                    restored.color shouldBe stroke.color
                    restored.createdAt shouldBe stroke.createdAt
                    
                    // Verify bounding box
                    restored.boundingBox.minX shouldBe stroke.boundingBox.minX
                    restored.boundingBox.minY shouldBe stroke.boundingBox.minY
                    restored.boundingBox.maxX shouldBe stroke.boundingBox.maxX
                    restored.boundingBox.maxY shouldBe stroke.boundingBox.maxY
                    
                    // Verify points count
                    restored.points.size shouldBe stroke.points.size
                }
            }
        }
    }

    /**
     * Property 19: Hierarchical structure maintains parent-child relationships
     */
    test("Property 19: Hierarchical structure maintains parent-child relationships") {
        checkAll(100, notebookArb) { notebook ->
            // Create pages for this notebook
            val pages = mutableListOf<Page>()
            checkAll(5, pageArb(notebook.id)) { page ->
                pages.add(page)
            }
            
            // Verify all pages reference the same notebook
            pages.forEach { page ->
                page.notebookId shouldBe notebook.id
            }
            
            // Create strokes for each page
            pages.forEach { page ->
                val strokes = mutableListOf<Stroke>()
                checkAll(3, strokeArb(page.id)) { stroke ->
                    strokes.add(stroke)
                }
                
                // Verify all strokes reference the correct page
                strokes.forEach { stroke ->
                    stroke.pageId shouldBe page.id
                }
            }
        }
    }

    /**
     * Property 19: Entity foreign key fields are correctly mapped
     */
    test("Property 19: Entity foreign key fields are correctly mapped") {
        checkAll(100, notebookArb) { notebook ->
            val notebookEntity = NotebookMapper.toEntity(notebook)
            
            checkAll(10, pageArb(notebook.id)) { page ->
                val pageEntity = PageMapper.toEntity(page)
                
                // Verify page entity has correct notebook foreign key
                pageEntity.notebookId shouldBe notebookEntity.id
                
                checkAll(5, strokeArb(page.id)) { stroke ->
                    val strokeEntity = strokeMapper.toEntity(stroke)
                    
                    // Verify stroke entity has correct page foreign key
                    strokeEntity.pageId shouldBe pageEntity.id
                }
            }
        }
    }
})
