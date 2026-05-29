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

    @Query("""
    SELECT * FROM movies 
    WHERE (:query IS NULL OR title LIKE '%' || :query || '%')
      AND (:genreId IS NULL OR genres LIKE '%"id":' || :genreId || '%')
      AND (year BETWEEN :yearFrom AND :yearTo)
      AND (:minRating IS NULL OR imdbRating >= :minRating)
    ORDER BY 
      CASE WHEN :sortBy = 'imdb_rating' AND :sortOrder = 'desc' THEN imdbRating END DESC,
      CASE WHEN :sortBy = 'year' AND :sortOrder = 'desc' THEN year END DESC,
      CASE WHEN :sortBy = 'title' AND :sortOrder = 'asc' THEN title END ASC
""")
    fun getMoviesFiltered(
        query: String?,
        genreId: Int?,
        yearFrom: Int?,
        yearTo: Int?,
        minRating: Float?,
        sortBy: String,
        sortOrder: String
    ): Flow<List<MovieData>>

}