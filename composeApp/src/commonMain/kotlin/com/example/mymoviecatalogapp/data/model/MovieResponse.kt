package com.example.mymoviecatalogapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MoviesResponse(
    @SerialName("items")
    val movieItems: List<MovieItem>,
    @SerialName("page")
    val page: Int,
    @SerialName("pageSize")
    val pageSize: Int,
    @SerialName("totalItems")
    val totalItems: Int,
    @SerialName("totalPages")
    val totalPages: Int
)
