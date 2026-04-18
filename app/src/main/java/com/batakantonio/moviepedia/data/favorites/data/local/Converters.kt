package com.batakantonio.moviepedia.data.favorites.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

class Converters {

    /**
     * Room TypeConverters to handle non-primitive data types.
     * Since SQLite cannot store Lists directly, serialize them into JSON Strings.
     */
    @TypeConverter
    fun fromStringList(list: List<String>?): String? {
        // Encode the list into a JSON string; return null if the list is null
        return list?.let { Json.encodeToString(it) }
    }

    /**
     * Decodes a JSON String back into a List of Strings.
     * Called by Room when fetching data from the database.
     */
    @TypeConverter
    fun toStringList(value: String): List<String> = Json.decodeFromString<List<String>>(value)
}