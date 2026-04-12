package com.example.mymoviecatalogapp.data.repository

import com.example.mymoviecatalogapp.data.model.MovieDetails
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.data.model.MovieTrailerItem
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun fetchAllMovies(query: String? = null, page: Int = 1): List<MovieItem>
    suspend fun fetchMovieById(id: String): MovieDetails?

    suspend fun fetchMovieTrailerById(id: String, type : String? = null): List<MovieTrailerItem>


}
