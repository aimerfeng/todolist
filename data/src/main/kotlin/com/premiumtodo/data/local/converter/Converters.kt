package com.premiumtodo.data.local.converter

import androidx.room.TypeConverter
import org.json.JSONArray

/**
 * Room TypeConverters for complex data types.
 */
class Converters {

    /**
     * Converts a list of strings to JSON string for storage.
     */
    @TypeConverter
    fun fromStringList(list: List<String>?): String? {
        return list?.let {
            JSONArray(it).toString()
        }
    }

    /**
     * Converts a JSON string back to a list of strings.
     */
    @TypeConverter
    fun toStringList(json: String?): List<String>? {
        return json?.let {
            val jsonArray = JSONArray(it)
            (0 until jsonArray.length()).map { i -> jsonArray.getString(i) }
        }
    }
}
