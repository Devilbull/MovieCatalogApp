package com.example.mymoviecatalogapp.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieCast(
    @SerialName("department")
    val department: String,
    @SerialName("imdbId")
    val imdbId: String,
    @SerialName("name")
    val name: String,
    @SerialName("professions")
    val professions: String? = null,
    @SerialName("profilePath")
    val profilePath: String? = null
)