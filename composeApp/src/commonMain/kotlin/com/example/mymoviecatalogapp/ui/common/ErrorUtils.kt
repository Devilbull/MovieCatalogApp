package com.example.mymoviecatalogapp.ui.common

import com.example.mymoviecatalogapp.data.model.MovieNotFound
import io.ktor.client.plugins.*
import io.ktor.client.statement.*
import io.ktor.utils.io.charsets.*
import kotlinx.serialization.json.Json


suspend fun Throwable.toUserMessage(): String {
    return when (this) {
        is ResponseException -> {
            try {

                val responseBody = this.response.bodyAsText(fallbackCharset = Charsets.UTF_8)
                val errorData = Json.decodeFromString<MovieNotFound>(responseBody)

                errorData.message
            } catch (e: Exception) {
                "Server error (${this.response.status.value})"
            }
        }
        else -> this.message ?: "Unexpected error"
    }
}