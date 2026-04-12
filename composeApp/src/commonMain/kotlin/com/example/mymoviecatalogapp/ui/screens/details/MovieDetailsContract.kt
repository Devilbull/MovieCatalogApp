package com.example.mymoviecatalogapp.ui.screens.details

import com.example.mymoviecatalogapp.data.model.MovieDetails
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.data.model.MovieTrailerItem
import com.example.mymoviecatalogapp.ui.screens.list.MovieCatalogListContract

interface MovieDetailsContract {


    data class UiState(
        val data: MovieDetails? = null,
        val trailer: MovieTrailerItem? = null,
        val isLoading: Boolean = false,
        val error: Throwable? = null,
    )

    sealed interface Intent {
        data object LoadMovie : Intent
        data class OpenTrailer(val url: String) : Intent
    }

}