package com.example.mymoviecatalogapp.data.db

import androidx.room.TypeConverter
import com.example.mymoviecatalogapp.data.model.Genre
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

class Converters {
    @TypeConverter
    fun fromGenreList(value: List<Genre>): String = Json.encodeToString(value)

    @TypeConverter
    fun toGenreList(value: String): List<Genre> = Json.decodeFromString(value)
}