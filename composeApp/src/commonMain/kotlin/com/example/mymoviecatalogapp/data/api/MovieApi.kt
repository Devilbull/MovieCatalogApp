package com.example.mymoviecatalogapp.data.api

import com.example.mymoviecatalogapp.data.model.MovieDetails
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.data.model.MovieTrailerItem
import com.example.mymoviecatalogapp.data.model.PaginatedResponse
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query

interface MovieApi {
    @GET("movies")
    suspend fun getAllMovies(
        @Query("query") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): PaginatedResponse<MovieItem>

    @GET("movies/{id}")
    suspend fun getMovieById(@Path("id") id: String): MovieDetails

    @GET("/movies/{id}/videos")
    suspend fun getMovieTrailer(
        @Path("id") id: String,
        @Query("type") type: String? = null
    ): List<MovieTrailerItem>

}