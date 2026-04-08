package com.example.mymoviecatalogapp.ui.screens.list

import com.example.mymoviecatalogapp.data.model.MovieItem

interface MovieCatalogListContract {

    data class UiState (
        val movies: List<MovieItem> = emptyList(),
        val isLoading: Boolean = false,
        val error: Throwable? = null,
    ){

    }
}