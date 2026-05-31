package com.example.mymoviecatalogapp.data.repository

import com.example.mymoviecatalogapp.data.db.MovieData
import com.example.mymoviecatalogapp.data.model.Genre
import com.example.mymoviecatalogapp.data.model.MovieCast
import com.example.mymoviecatalogapp.data.model.MovieDetails
import com.example.mymoviecatalogapp.data.model.MovieImagesResponse
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.data.model.MovieTrailerItem
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun fetchAllMovies(query: String? = null,
                               page: Int = 1,
                               sortBy: String? = null,
                               sortOrder: String? = null,
                               genreId: Int? = null,
                               minRating: Float? = null,
                               yearFrom: Int? = null,
                               yearTo: Int? = null
    ): Flow<List<MovieItem>>
    suspend fun fetchMovieById(id: String): MovieDetails?
    suspend fun backgroundFetchingRestOfMovies()
    suspend fun fetchMovieTrailerById(id: String, type : String? = null): List<MovieTrailerItem>

    suspend fun fetchMovieCastById(id: String, page: Int = 1): List<MovieCast>

    suspend fun fetchMovieImagesById(id: String, type : String? = null): MovieImagesResponse

    suspend fun fetchAllGenres(query: String? = null) : List<Genre>

    fun getFavoriteMovies(): Flow<List<MovieItem>>
    fun getWatchLaterMovies(): Flow<List<MovieItem>>

    suspend fun toggleFavorite(movieId: String, isFavoriteNow: Boolean)
    suspend fun toggleWatchlist(movieId: String, isWatchlistNow: Boolean)

    suspend fun syncFavAndWatchLaterLists()

    suspend fun clearFavaAndWatchLater()

    suspend fun getLocalMovieDetails(id: String): MovieDetails?

    suspend fun getMoviesOfflineFiltered(
        query: String?,
        genreId: Int?,
        yearFrom: Int?,
        yearTo: Int?,
        minRating: Float?,
        sortBy: String,
        sortOrder: String,
    ): Flow<List<MovieData>>

    suspend fun getAllQuizMovies(): List<MovieItem>
}
