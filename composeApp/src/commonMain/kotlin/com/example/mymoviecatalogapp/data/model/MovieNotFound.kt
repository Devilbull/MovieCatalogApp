package com.example.mymoviecatalogapp.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieNotFound(
    @SerialName("error")
    val error: String,
    @SerialName("httpCode")
    val httpCode: Int,
    @SerialName("message")
    val message: String
)