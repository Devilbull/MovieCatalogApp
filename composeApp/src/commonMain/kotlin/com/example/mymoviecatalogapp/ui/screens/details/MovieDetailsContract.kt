package com.example.mymoviecatalogapp.ui.screens.details

import com.example.mymoviecatalogapp.data.model.MovieItem

interface MovieDetailsContract {


    data class UiState(
        val data: MovieItem? = null,
        val isLoading: Boolean = false,
        val error: Throwable? = null,
    )

    sealed class UiEvent{
        data object ClickData : UiEvent()
    }

}