package com.example.mymoviecatalogapp.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.mymoviecatalogapp.data.model.Genre
import com.example.mymoviecatalogapp.data.model.MovieItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "movies")
data class MovieData(
    @SerialName("genres")
    val genres: List<Genre>,
    @SerialName("imdbId")
    @PrimaryKey val imdbId: String,
    @SerialName("imdbRating")
    val imdbRating: Double,
    @SerialName("imdbVotes")
    val imdbVotes: Int,
    @SerialName("posterPath")
    val posterPath: String,
    @SerialName("title")
    val title: String,
    @SerialName("year")
    val year: Int,
    @SerialName("favorite")
    val isFavorite: Boolean = false,
    @SerialName("watchlist")
    val isWatchlist: Boolean = false
)


fun MovieData.toMovieItem(): MovieItem {
        return MovieItem(
            genres = this.genres,
            imdbId = this.imdbId,
            imdbRating = this.imdbRating,
            imdbVotes = this.imdbVotes,
            posterPath = this.posterPath,
            title = this.title,
            year = this.year
        )
}
