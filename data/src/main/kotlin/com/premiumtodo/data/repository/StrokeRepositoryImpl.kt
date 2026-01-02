package com.premiumtodo.data.repository

import com.premiumtodo.data.local.dao.StrokeDao
import com.premiumtodo.data.mapper.StrokeMapper
import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.repository.StrokeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of StrokeRepository using Room database.
 */
@Singleton
class StrokeRepositoryImpl @Inject constructor(
    private val strokeDao: StrokeDao,
    private val strokeMapper: StrokeMapper
) : StrokeRepository {

    override fun getStrokesByPage(pageId: String): Flow<List<Stroke>> {
        return strokeDao.getStrokesByPageFlow(pageId).map { entities ->
            entities.map { strokeMapper.toDomain(it) }
        }
    }

    override suspend fun getStrokesInRegion(pageId: String, region: BoundingBox): List<Stroke> {
        return strokeDao.getStrokesInRegion(
            pageId = pageId,
            left = region.minX,
            top = region.minY,
            right = region.maxX,
            bottom = region.maxY
        ).map { strokeMapper.toDomain(it) }
    }

    override suspend fun getStrokeById(strokeId: String): Stroke? {
        return strokeDao.getStrokeById(strokeId)?.let { strokeMapper.toDomain(it) }
    }

    override suspend fun insertStroke(stroke: Stroke) {
        strokeDao.insertStroke(strokeMapper.toEntity(stroke))
    }

    override suspend fun insertStrokes(strokes: List<Stroke>) {
        strokeDao.insertStrokes(strokes.map { strokeMapper.toEntity(it) })
    }

    override suspend fun updateStroke(stroke: Stroke) {
        strokeDao.insertStroke(strokeMapper.toEntity(stroke))
    }

    override suspend fun deleteStroke(strokeId: String) {
        strokeDao.deleteStrokeById(strokeId)
    }

    override suspend fun deleteStrokesByPage(pageId: String) {
        strokeDao.deleteStrokesByPage(pageId)
    }
}
