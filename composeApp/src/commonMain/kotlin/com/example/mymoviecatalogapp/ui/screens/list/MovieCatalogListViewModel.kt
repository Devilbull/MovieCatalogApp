package com.example.mymoviecatalogapp.ui.screens.list

import androidx.lifecycle.ViewModel
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MovieCatalogListViewModel(
    private val repository: MovieRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MovieCatalogListContract.UiState())
    val state = _state.asStateFlow()
}