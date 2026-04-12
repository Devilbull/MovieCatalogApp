package com.example.mymoviecatalogapp.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieDetails(
    @SerialName("backdropPath")
    val backdropPath: String,
    @SerialName("budget")
    val budget: Int,
    @SerialName("genres")
    val genres: List<Genre>,
    @SerialName("homepage")
    val homepage: String,
    @SerialName("imdbId")
    val imdbId: String,
    @SerialName("imdbRating")
    val imdbRating: Double,
    @SerialName("imdbVotes")
    val imdbVotes: Int,
    @SerialName("languageCode")
    val languageCode: String,
    @SerialName("originalTitle")
    val originalTitle: String,
    @SerialName("overview")
    val overview: String,
    @SerialName("popularity")
    val popularity: Double,
    @SerialName("posterPath")
    val posterPath: String,
    @SerialName("releaseDate")
    val releaseDate: String,
    @SerialName("revenue")
    val revenue: Int,
    @SerialName("runtime")
    val runtime: Int,
    @SerialName("tagline")
    val tagline: String,
    @SerialName("title")
    val title: String,
    @SerialName("tmdbId")
    val tmdbId: Int,
    @SerialName("tmdbRating")
    val tmdbRating: Double,
    @SerialName("tmdbVotes")
    val tmdbVotes: Int,
    @SerialName("year")
    val year: Int
)