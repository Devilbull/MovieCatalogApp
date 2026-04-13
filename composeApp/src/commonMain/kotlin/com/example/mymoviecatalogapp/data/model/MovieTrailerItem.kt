package com.example.mymoviecatalogapp.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
@Serializable
data class MovieTrailerItem(
    val key: String,
    val site: String? = null,
    val name: String? = null,
    val type: String? = null,
    val official: Boolean = false,
    val publishedAt: String? = null
)