package com.premiumtodo.data.mapper

import com.premiumtodo.data.local.entity.StrokeEntity
import com.premiumtodo.data.local.serializer.StrokePointSerializer
import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.StrokePoint
import com.premiumtodo.data.local.serializer.StrokePoint as DataStrokePoint
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mapper for converting between Stroke domain model and StrokeEntity.
 */
@Singleton
class StrokeMapper @Inject constructor() {

    /**
     * Converts a StrokeEntity to a domain Stroke.
     */
    fun toDomain(entity: StrokeEntity): Stroke {
        val dataPoints = StrokePointSerializer.deserialize(entity.pointsBlob)
        return Stroke(
            id = entity.id,
            pageId = entity.pageId,
            points = dataPoints.map { it.toDomainPoint() },
            brushId = entity.brushId,
            color = entity.color,
            boundingBox = BoundingBox(
                minX = entity.minX,
                minY = entity.minY,
                maxX = entity.maxX,
                maxY = entity.maxY
            ),
            createdAt = entity.createdAt
        )
    }

    /**
     * Converts a domain Stroke to a StrokeEntity.
     */
    fun toEntity(stroke: Stroke): StrokeEntity {
        val dataPoints = stroke.points.map { it.toDataPoint() }
        return StrokeEntity(
            id = stroke.id,
            pageId = stroke.pageId,
            brushId = stroke.brushId,
            color = stroke.color,
            pointsBlob = StrokePointSerializer.serialize(dataPoints),
            minX = stroke.boundingBox.minX,
            minY = stroke.boundingBox.minY,
            maxX = stroke.boundingBox.maxX,
            maxY = stroke.boundingBox.maxY,
            createdAt = stroke.createdAt
        )
    }

    private fun DataStrokePoint.toDomainPoint(): StrokePoint {
        return StrokePoint(
            x = x,
            y = y,
            pressure = pressure,
            tiltX = tiltX,
            tiltY = tiltY,
            timestamp = timestamp
        )
    }

    private fun StrokePoint.toDataPoint(): DataStrokePoint {
        return DataStrokePoint(
            x = x,
            y = y,
            pressure = pressure,
            tiltX = tiltX,
            tiltY = tiltY,
            timestamp = timestamp
        )
    }
}
