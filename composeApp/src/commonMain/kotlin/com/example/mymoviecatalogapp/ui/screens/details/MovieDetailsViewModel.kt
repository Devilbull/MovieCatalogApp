package com.example.mymoviecatalogapp.ui.screens.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import com.example.mymoviecatalogapp.ui.common.toUserMessage
import com.example.mymoviecatalogapp.ui.navigation.movieIdOrThrow
import com.example.mymoviecatalogapp.ui.screens.list.MovieCatalogListContract
import kotlinx.coroutines.async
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
            is MovieDetailsContract.Intent.OpenTrailer -> openTrailer(argMoviesId)

        }

    }

    private fun openTrailer(argMoviesId: String) {

    }


    //TODO kad vidimo koji state cu koristiti ovde
    private fun loadMovie(argMoviesId: String){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true)  }

            val detailsDeferred = async { runCatching { movieRepository.fetchMovieById(argMoviesId) } }
            val trailersDeferred = async { runCatching { movieRepository.fetchMovieTrailerById(argMoviesId) } }

            val detailsRes = detailsDeferred.await()
            val trailersRes = trailersDeferred.await()

            if(detailsRes.isSuccess){
                val movieDetials = detailsRes.getOrNull()

                val trailers = trailersRes.getOrNull()?: emptyList()
                val mainTrailer = trailers.firstOrNull() { it.official } ?: trailers.firstOrNull()



                _state.update {
                    it.copy(
                        data = movieDetials,
                        trailer = mainTrailer,
                        isLoading = false, error = null
                    )
                }

            }else{
                val errorThrowable = detailsRes.exceptionOrNull()
                val userFriendlyMessage = errorThrowable?.toUserMessage() ?: "Loading error"

                _state.update {
                    it.copy(
                        isLoading = false,
                        error = Exception(userFriendlyMessage)
                    )
                }
            }



        }
    }
}