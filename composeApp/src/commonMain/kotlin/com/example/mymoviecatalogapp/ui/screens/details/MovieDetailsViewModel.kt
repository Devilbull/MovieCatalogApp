package com.example.mymoviecatalogapp.ui.screens.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import com.example.mymoviecatalogapp.ui.navigation.movieIdOrThrow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val movieRepository: MovieRepository
) : ViewModel() {
    private val argMoviesId = savedStateHandle.movieIdOrThrow


    init{
        loadMovie(argMoviesId)
    }

    //TODO kad vidimo koji state cu koristiti ovde
    private fun loadMovie(argMoviesId: String){
        viewModelScope.launch {
            runCatching {
                movieRepository.fetchMovieById(id = argMoviesId)
            }.fold(
                onSuccess = {

                },
                onFailure = {

                }
            )
        }
    }
}