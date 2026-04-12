package com.example.mymoviecatalogapp.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieTrailerItem(
    @SerialName("key")
    val key: String,
    @SerialName("name")
    val name: String,
    @SerialName("official")
    val official: Boolean,
    @SerialName("publishedAt")
    val publishedAt: String,
    @SerialName("site")
    val site: String,
    @SerialName("type")
    val type: String
)