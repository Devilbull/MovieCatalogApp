package com.example.mymoviecatalogapp.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies")
    suspend fun getAllMovies(): List<MovieData>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(movies: List<MovieData>)

    @Query("UPDATE movies SET isFavorite = :isFav WHERE imdbId = :id")
    suspend fun updateFavorite(id: String, isFav: Boolean)

    @Query("UPDATE movies SET isWatchlist = :isWatch WHERE imdbId = :id")
    suspend fun updateWatchLaterList(id: String, isWatch: Boolean)

    @Query("SELECT * FROM movies WHERE isFavorite = 1")
    fun getFavoriteMovies(): Flow<List<MovieData>>

    @Query("SELECT * FROM movies WHERE isWatchlist = 1")
    fun getWatchLaterMovies(): Flow<List<MovieData>>
    @Query("UPDATE movies SET isFavorite = 0, isWatchlist = 0")
    suspend fun clearFavAndWatchLater()

}