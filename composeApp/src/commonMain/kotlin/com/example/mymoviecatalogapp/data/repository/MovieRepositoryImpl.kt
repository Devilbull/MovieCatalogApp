package com.example.mymoviecatalogapp.data.repository

import com.example.mymoviecatalogapp.data.model.MovieItem

interface MovieRepository {
    suspend fun fetchAllMovies(): List<MovieItem>
    suspend fun fetchMovieById(id: String): MovieItem?
}

class MovieRepositoryImpl(
    // private val api: MovieApi // Ovde će kasnije doći tvoj API klijent
) : MovieRepository {
    override suspend fun fetchAllMovies(): List<MovieItem> = emptyList() // tvoja logika
    override suspend fun fetchMovieById(id: String): MovieItem? = null
}