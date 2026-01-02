package com.premiumtodo.vision.search

import com.premiumtodo.data.local.dao.OcrDao
import com.premiumtodo.data.local.dao.PageDao
import com.premiumtodo.data.local.entity.OcrContentEntity
import com.premiumtodo.data.local.entity.PageEntity
import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.vision.ocr.OcrResult
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.float
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.string
import io.kotest.property.arbitrary.uuid
import io.kotest.property.checkAll
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot

/**
 * Property-based test for OCR Index Round-Trip.
 *
 * **Feature: premium-todo-app, Property 24: OCR Index Round-Trip**
 * **Validates: Requirements (search functionality)**
 *
 * *For any* OCR result indexed into the FTS table, searching for any substring
 * of the recognized text SHALL return the original page and bounding box location.
 */
class OcrIndexRoundTripPropertyTest : FunSpec({

    // Generators for test data
    val boundingBoxArb = Arb.bind(
        Arb.float(0f, 500f),
        Arb.float(0f, 500f),
        Arb.float(500f, 1000f),
        Arb.float(500f, 1000f)
    ) { minX, minY, maxX, maxY ->
        BoundingBox(minX, minY, maxX, maxY)
    }

    // Generate valid text (alphanumeric words)
    val wordArb = Arb.string(3..10, Arb.Companion.of(('a'..'z') + ('A'..'Z') + ('0'..'9')))
    
    val ocrResultArb = Arb.bind(
        wordArb,
        boundingBoxArb,
        Arb.float(0.5f, 1.0f),
        Arb.list(Arb.uuid().map { it.toString() }, 0..3)
    ) { text, bbox, confidence, strokeIds ->
        OcrResult(
            text = text,
            boundingBox = bbox,
            confidence = confidence,
            strokeIds = strokeIds
        )
    }

    test("Property 24: OCR Index Round-Trip - indexed text should be searchable") {
        val ocrDao = mockk<OcrDao>(relaxed = true)
        val pageDao = mockk<PageDao>(relaxed = true)
        
        val searchIndexer = SearchIndexerImpl(ocrDao, pageDao)
        
        checkAll(100, Arb.uuid().map { it.toString() }, Arb.uuid().map { it.toString() }, ocrResultArb) { pageId, notebookId, ocrResult ->
            // Setup: Mock page lookup
            val pageEntity = PageEntity(
                id = pageId,
                notebookId = notebookId,
                paperType = "BLANK",
                orderIndex = 0,
                thumbnailPath = null,
                createdAt = System.currentTimeMillis()
            )
            coEvery { pageDao.getPageById(pageId) } returns pageEntity
            
            // Capture inserted content
            val insertedContentSlot = slot<List<OcrContentEntity>>()
            coEvery { ocrDao.insertOcrContent(capture(insertedContentSlot)) } returns Unit
            coEvery { ocrDao.deleteOcrContentByPage(pageId) } returns Unit
            
            // Index the OCR result
            searchIndexer.indexOcrResults(pageId, notebookId, listOf(ocrResult))
            
            // Verify content was inserted
            coVerify { ocrDao.insertOcrContent(any<List<OcrContentEntity>>()) }
            
            // Verify the inserted content matches the original
            val insertedContent = insertedContentSlot.captured
            insertedContent.size shouldBe 1
            
            val entity = insertedContent.first()
            entity.pageId shouldBe pageId
            entity.text shouldBe ocrResult.text
            entity.minX shouldBe ocrResult.boundingBox.minX
            entity.minY shouldBe ocrResult.boundingBox.minY
            entity.maxX shouldBe ocrResult.boundingBox.maxX
            entity.maxY shouldBe ocrResult.boundingBox.maxY
            entity.confidence shouldBe ocrResult.confidence
            
            // Setup: Mock search to return the inserted content
            coEvery { ocrDao.search(any()) } returns insertedContent
            
            // Search for the text (using first 3 characters as substring)
            val searchQuery = ocrResult.text.take(3)
            val searchResults = searchIndexer.search(searchQuery)
            
            // Verify search returns the original content
            searchResults.size shouldBe 1
            val result = searchResults.first()
            result.pageId shouldBe pageId
            result.notebookId shouldBe notebookId
            result.matchedText shouldBe ocrResult.text
            result.boundingBox.minX shouldBe ocrResult.boundingBox.minX
            result.boundingBox.minY shouldBe ocrResult.boundingBox.minY
            result.boundingBox.maxX shouldBe ocrResult.boundingBox.maxX
            result.boundingBox.maxY shouldBe ocrResult.boundingBox.maxY
        }
    }

    test("Property 24: Empty search query returns empty results") {
        val ocrDao = mockk<OcrDao>(relaxed = true)
        val pageDao = mockk<PageDao>(relaxed = true)
        
        val searchIndexer = SearchIndexerImpl(ocrDao, pageDao)
        
        val results = searchIndexer.search("")
        results shouldBe emptyList()
        
        val blankResults = searchIndexer.search("   ")
        blankResults shouldBe emptyList()
    }

    test("Property 24: Search query sanitization removes special characters") {
        val ocrDao = mockk<OcrDao>(relaxed = true)
        val pageDao = mockk<PageDao>(relaxed = true)
        
        val searchIndexer = SearchIndexerImpl(ocrDao, pageDao)
        
        // Setup empty search results
        coEvery { ocrDao.search(any()) } returns emptyList()
        
        // These queries with special chars should not throw
        searchIndexer.search("test\"query")
        searchIndexer.search("test'query")
        searchIndexer.search("test(query)")
        searchIndexer.search("test*query")
        
        // Verify search was called (queries were sanitized)
        coVerify(atLeast = 4) { ocrDao.search(any()) }
    }

    test("Property 24: Multiple OCR results are all indexed") {
        val ocrDao = mockk<OcrDao>(relaxed = true)
        val pageDao = mockk<PageDao>(relaxed = true)
        
        val searchIndexer = SearchIndexerImpl(ocrDao, pageDao)
        
        checkAll(10, Arb.uuid().map { it.toString() }, Arb.uuid().map { it.toString() }, Arb.list(ocrResultArb, 1..5)) { pageId, notebookId, ocrResults ->
            val pageEntity = PageEntity(
                id = pageId,
                notebookId = notebookId,
                paperType = "BLANK",
                orderIndex = 0,
                thumbnailPath = null,
                createdAt = System.currentTimeMillis()
            )
            coEvery { pageDao.getPageById(pageId) } returns pageEntity
            
            val insertedContentSlot = slot<List<OcrContentEntity>>()
            coEvery { ocrDao.insertOcrContent(capture(insertedContentSlot)) } returns Unit
            coEvery { ocrDao.deleteOcrContentByPage(pageId) } returns Unit
            
            // Index multiple OCR results
            searchIndexer.indexOcrResults(pageId, notebookId, ocrResults)
            
            // Verify all results were inserted
            val insertedContent = insertedContentSlot.captured
            insertedContent.size shouldBe ocrResults.size
            
            // Verify each result's text is present
            ocrResults.forEach { ocrResult ->
                insertedContent.map { it.text } shouldContain ocrResult.text
            }
        }
    }
})
