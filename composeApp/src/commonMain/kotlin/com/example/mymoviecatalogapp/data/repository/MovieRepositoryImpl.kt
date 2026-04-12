package com.example.mymoviecatalogapp.data.repository

import com.example.mymoviecatalogapp.data.api.MovieApi
import com.example.mymoviecatalogapp.data.model.MovieCast
import com.example.mymoviecatalogapp.data.model.MovieDetails
import com.example.mymoviecatalogapp.data.model.MovieImagesResponse
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.data.model.MovieTrailerItem
import com.example.mymoviecatalogapp.data.model.PaginatedResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow


class MovieRepositoryImpl(
    private val movieApi: MovieApi
) : MovieRepository {

    override suspend fun fetchAllMovies(query: String?, page: Int): List<MovieItem> {
        return movieApi.getAllMovies(query = query, page = page).items
    }

    override suspend fun fetchMovieById(id: String): MovieDetails? {
        return movieApi.getMovieById(id)
    }

    override suspend fun fetchMovieTrailerById(
        id: String,
        type: String?
    ): List<MovieTrailerItem> {
        return movieApi.getMovieTrailer(id,type)
    }

    override suspend fun fetchMovieCastById(
        id: String,
        page: Int
    ): List<MovieCast> {
        return movieApi.getMovieCast(id = id,page=page).items
    }

    override suspend fun fetchMovieImagesById(
        id: String,
        type: String?
    ): MovieImagesResponse {
        return movieApi.getMovieImages(id = id)
    }
}