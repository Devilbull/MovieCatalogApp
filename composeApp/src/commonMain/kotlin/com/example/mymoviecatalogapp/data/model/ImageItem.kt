package com.example.mymoviecatalogapp.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ImageItem(
    @SerialName("filePath")
    val filePath: String,
    @SerialName("width")
    val width: Int? = null,
    @SerialName("height")
    val height: Int? = null,
    @SerialName("voteAverage")
    val voteAverage: Float? = null,
    @SerialName("language")
    val language: String? = null
)