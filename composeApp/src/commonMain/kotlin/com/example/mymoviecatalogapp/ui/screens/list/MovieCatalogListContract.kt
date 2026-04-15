package com.example.mymoviecatalogapp.ui.screens.list

import com.example.mymoviecatalogapp.data.model.Genre
import com.example.mymoviecatalogapp.data.model.MovieItem

interface MovieCatalogListContract {

    data class UiState (
        val movies: List<MovieItem> = emptyList(),
        val genres: List<Genre>? = emptyList(),
        val sort: String = "Rating",
        val isLoading: Boolean = false,
        val selectedGenreId: Int? = -1,
        val error: Throwable? = null,
        val query: String? = null,
    ){

    }
    sealed interface Intent {
        data object LoadMovies : Intent
        data class SearchChanged(val query: String) : Intent
        data object ClearFilters : Intent
        data class SortChanged(val newSort: String) : Intent
        data class GenreSelected(val genreId: Int) : Intent
        data object LoadGenres : Intent

    }
}