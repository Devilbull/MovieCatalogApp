package com.example.mymoviecatalogapp.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieImagesResponse(
    @SerialName("posters")
    val posters: List<ImageItem>,
    @SerialName("backdrops")
    val backdrops: List<ImageItem>,
    @SerialName("logos")
    val logos: List<ImageItem>
)