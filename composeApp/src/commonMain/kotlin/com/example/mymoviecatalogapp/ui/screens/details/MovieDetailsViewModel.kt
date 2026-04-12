package com.example.mymoviecatalogapp.ui.screens.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import com.example.mymoviecatalogapp.ui.navigation.movieIdOrThrow
import com.example.mymoviecatalogapp.ui.screens.list.MovieCatalogListContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MovieDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val movieRepository: MovieRepository
) : ViewModel() {
    private val _state = MutableStateFlow(MovieDetailsContract.UiState())
    val state = _state.asStateFlow()
    private val argMoviesId = savedStateHandle.movieIdOrThrow


    init{
        onIntent(MovieDetailsContract.Intent.LoadMovie)
    }

    fun onIntent(intent: MovieDetailsContract.Intent){
        when(intent){
            is MovieDetailsContract.Intent.LoadMovie -> loadMovie(argMoviesId)

        }

    }


    //TODO kad vidimo koji state cu koristiti ovde
    private fun loadMovie(argMoviesId: String){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true)  }
            runCatching {
               movieRepository.fetchMovieById(id = argMoviesId)
            }.fold(
                onSuccess = { movieDetials ->
                 _state.update {
                        it.copy(data = movieDetials, isLoading = false, error = null)
                    }
                },
                onFailure = { throwable ->
                    _state.update {
                        it.copy(isLoading = false, error = throwable)
                    }
                }
            )
        }
    }
}