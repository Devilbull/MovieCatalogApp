package com.example.mymoviecatalogapp.data.repository

import com.example.mymoviecatalogapp.data.api.MovieApi
import com.example.mymoviecatalogapp.data.db.MovieDao
import com.example.mymoviecatalogapp.data.db.MovieData
import com.example.mymoviecatalogapp.data.model.Genre
import com.example.mymoviecatalogapp.data.model.MovieCast
import com.example.mymoviecatalogapp.data.model.MovieDetails
import com.example.mymoviecatalogapp.data.model.MovieImagesResponse
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.data.model.MovieTrailerItem
import com.example.mymoviecatalogapp.data.model.PaginatedResponse
import io.github.aakira.napier.Napier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn


class MovieRepositoryImpl(
    private val movieApi: MovieApi,
    private val movieDao: MovieDao
) : MovieRepository {

    override suspend fun fetchAllMovies(
        query: String?,
        page: Int,
        sortBy: String?,
        sortOrder: String?,
        genreId: Int? ,
        minRating: Float?,
        yearFrom: Int?,
        yearTo: Int?
    ): Flow<List<MovieItem>> = flow {
        //Napier.d(tag = "MOJA_APLIKACIJA") {"Šaljem API-ju sort ključ: $sortBy"}

        val moviesDB = movieDao.getAllMovies().map {
            movieDB ->
            MovieItem(
                genres = movieDB.genres,
                imdbId = movieDB.imdbId,
                imdbRating = movieDB.imdbRating,
                imdbVotes = movieDB.imdbVotes,
                posterPath = movieDB.posterPath,
                title = movieDB.title,
                year = movieDB.year
            )
        }
        emit(value = moviesDB)
        try{
            val response = movieApi.getAllMovies(
                query = query,
                page = page,
                sortBy = sortBy,
                sortOrder = sortOrder,
                genreId = genreId,
                minRating = minRating,
                yearFrom = yearFrom,
                yearTo = yearTo
            )

            val moviesFromAPI = response.items

            val moviesToDB = moviesFromAPI.map {
                    movie ->
                MovieData(
                    imdbId = movie.imdbId,
                    title = movie.title,
                    year = movie.year,
                    posterPath = movie.posterPath,
                    imdbRating = movie.imdbRating,
                    imdbVotes = movie.imdbVotes,
                    genres = movie.genres
                )
            }


            movieDao.insertAll(moviesToDB)

            emit(value = moviesFromAPI)

        }catch (e: Exception){
            e.printStackTrace()
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun fetchMovieById(id: String): MovieDetails? {
        try{
            val movieDetails  = movieApi.getMovieById(id)
            return movieDetails
        }catch (e: Exception){
           return null
        }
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

    override suspend fun fetchAllGenres(query: String?): List<Genre> {
        return movieApi.getGenres(query = query)
    }
}