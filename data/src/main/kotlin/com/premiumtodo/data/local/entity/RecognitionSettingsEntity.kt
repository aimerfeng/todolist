package com.premiumtodo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity storing symbol recognition settings.
 */
@Entity(tableName = "recognition_settings")
data class RecognitionSettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    val masterEnabled: Boolean = true,
    val checkboxEnabled: Boolean = true,
    val strikethroughEnabled: Boolean = true,
    val starEnabled: Boolean = true,
    val wavyLineEnabled: Boolean = true,
    val arrowEnabled: Boolean = true,
    val circleEnabled: Boolean = true,
    val sensitivity: Float = 0.5f
)
