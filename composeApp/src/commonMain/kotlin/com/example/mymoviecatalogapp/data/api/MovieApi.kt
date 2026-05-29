package com.example.mymoviecatalogapp.data.api

import com.example.mymoviecatalogapp.data.model.Genre
import com.example.mymoviecatalogapp.data.model.MovieCast
import com.example.mymoviecatalogapp.data.model.MovieDetails
import com.example.mymoviecatalogapp.data.model.MovieImagesResponse
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.data.model.MovieTrailerItem
import com.example.mymoviecatalogapp.data.model.PaginatedResponse
import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query

interface MovieApi {
    @GET("movies")
    suspend fun getAllMovies(
        @Query("query") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
        @Query("sort_by") sortBy: String? = null,
        @Query("sort_order") sortOrder: String? = null,
        @Query("genre_id") genreId: Int? = null,
        @Query("min_rating") minRating: Float? = null,
        @Query("min_year") yearFrom: Int? = null,
        @Query("max_year") yearTo: Int? = null
    ): PaginatedResponse<MovieItem>

    @GET("movies/{id}")
    suspend fun getMovieById(@Path("id") id: String): MovieDetails

    @GET("movies/{id}/videos")
    suspend fun getMovieTrailer(
        @Path("id") id: String,
        @Query("type") type: String? = null
    ): List<MovieTrailerItem>

    @GET("movies/{id}/cast")
    suspend fun getMovieCast(
        @Path("id") id: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): PaginatedResponse<MovieCast>

    @GET("movies/{id}/images")
    suspend fun getMovieImages(
        @Path("id") id: String,
        @Query("type") type: String? = null
    ): MovieImagesResponse

    @GET("genres")
    suspend fun getGenres(
        @Query("query") query: String? = null,
    ): List<Genre>

    @GET("me/favorites")
    suspend fun getFavoriteMovies(): List<MovieItem>

    @POST("me/favorites/{movie_id}")
    suspend fun addMovieToFavorites(
        @Path("movie_id") id: String,
    )

    @DELETE("me/favorites/{movie_id}")
    suspend fun removeMovieFromFavorites(
        @Path("movie_id") id: String,
    )


    @GET("me/watchlist")
    suspend fun getWatchLaterMovies(): List<MovieItem>

    @POST("me/watchlist/{movie_id}")
    suspend fun addMovieToWatchLaterList(
        @Path("movie_id") id: String,
    )
    @DELETE("me/watchlist/{movie_id}")
    suspend fun removeMovieFromWatchLaterList(
        @Path("movie_id") id: String,
    )


}