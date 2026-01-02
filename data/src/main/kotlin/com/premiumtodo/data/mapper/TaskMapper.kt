package com.premiumtodo.data.mapper

import com.premiumtodo.data.local.entity.TaskEntity
import com.premiumtodo.domain.model.PointF
import com.premiumtodo.domain.model.Task
import org.json.JSONArray
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Mapper for converting between Task domain model and TaskEntity.
 */
object TaskMapper {

    /**
     * Converts a TaskEntity to a domain Task.
     */
    fun toDomain(entity: TaskEntity): Task {
        return Task(
            id = entity.id,
            checkboxStrokeId = entity.checkboxStrokeId,
            descriptionStrokeIds = parseStrokeIds(entity.descriptionStrokeIdsJson),
            canvasPosition = PointF(entity.canvasX, entity.canvasY),
            isCompleted = entity.isCompleted,
            isImportant = entity.isImportant,
            dueDate = entity.dueDate?.let { 
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate() 
            },
            createdAt = Instant.ofEpochMilli(entity.createdAt),
            completedAt = entity.completedAt?.let { Instant.ofEpochMilli(it) },
            notebookId = entity.notebookId,
            pageId = entity.pageId
        )
    }

    /**
     * Converts a domain Task to a TaskEntity.
     */
    fun toEntity(task: Task): TaskEntity {
        return TaskEntity(
            id = task.id,
            checkboxStrokeId = task.checkboxStrokeId,
            descriptionStrokeIdsJson = serializeStrokeIds(task.descriptionStrokeIds),
            canvasX = task.canvasPosition.x,
            canvasY = task.canvasPosition.y,
            isCompleted = task.isCompleted,
            isImportant = task.isImportant,
            dueDate = task.dueDate?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli(),
            createdAt = task.createdAt.toEpochMilli(),
            completedAt = task.completedAt?.toEpochMilli(),
            notebookId = task.notebookId,
            pageId = task.pageId
        )
    }

    private fun parseStrokeIds(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        return try {
            val jsonArray = JSONArray(json)
            (0 until jsonArray.length()).map { jsonArray.getString(it) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun serializeStrokeIds(ids: List<String>): String {
        return JSONArray(ids).toString()
    }
}
