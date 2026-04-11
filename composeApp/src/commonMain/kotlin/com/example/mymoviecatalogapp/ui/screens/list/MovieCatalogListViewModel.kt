package com.example.mymoviecatalogapp.ui.screens.list

import androidx.compose.animation.veilOut
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Query
import com.example.mymoviecatalogapp.data.api.MovieApi
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MovieCatalogListViewModel(
    private val movieRepository: MovieRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MovieCatalogListContract.UiState())
    val state = _state.asStateFlow()

    init {
        onIntent(MovieCatalogListContract.Intent.LoadMovies)

    }

    fun onIntent(intent: MovieCatalogListContract.Intent){
        when(intent){
            is MovieCatalogListContract.Intent.LoadMovies -> fetchMovies()
            is MovieCatalogListContract.Intent.SearchChanged -> fetchMovies(intent.query)
            is MovieCatalogListContract.Intent.ClearFilters ->  fetchMovies(null)
        }

    }



    private fun fetchMovies(query: String? = null){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, query = query) }

            try{
                val movies = movieRepository.fetchAllMovies(query = query)
                _state.update {
                    it.copy( movies=movies, isLoading = false, error = null)
                }

            }catch (e: Exception){
                _state.update { it.copy(isLoading = false, error = e) }
            }
        }
    }


}