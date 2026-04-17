package com.example.mymoviecatalogapp.ui.screens.list

import com.example.mymoviecatalogapp.data.model.Genre
import com.example.mymoviecatalogapp.data.model.MovieItem

interface MovieCatalogListContract {

    data class UiState (
        val movies: List<MovieItem> = emptyList(),
        val totalResults: Int = 0,
        val genres: List<Genre>? = emptyList(),
        val sort: String = "Rating",
        val isLoading: Boolean = false,
        val selectedGenreId: Int? = null,
        val title: String? = null,
        val yearFrom: Int? = 1920,
        val yearTo: Int? = 2026,
        val minRating: Float? = null,
        val error: Throwable? = null,
        val query: String? = null,
        val resetFiltersTrigger: Int = 0
    ){

    }

    sealed interface Intent {
        data object LoadMovies : Intent
        data class SearchChanged(val query: String) : Intent
        data object ClearFilters : Intent
        data class SortChanged(val newSort: String) : Intent
        data class GenreSelected(val genreId: Int) : Intent
        data object LoadGenres : Intent
        data class ApplyFilters(
            val yearFrom: Int,
            val yearTo: Int,
            val minRating: Float
        ) : Intent

    }
}