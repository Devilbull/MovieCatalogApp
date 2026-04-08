package com.example.mymoviecatalogapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieItem(
    @SerialName("genres")
    val genres: List<Genre>,
    @SerialName("imdbId")
    val imdbId: String,
    @SerialName("imdbRating")
    val imdbRating: Double,
    @SerialName("imdbVotes")
    val imdbVotes: Int,
    @SerialName("posterPath")
    val posterPath: String,
    @SerialName("title")
    val title: String,
    @SerialName("year")
    val year: Int
)
