package com.example.mymoviecatalogapp.ui.screens.details


import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import com.example.mymoviecatalogapp.ui.common.toUserMessage
import com.example.mymoviecatalogapp.ui.navigation.movieIdOrThrow
import io.github.aakira.napier.Napier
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
            is MovieDetailsContract.Intent.Retry -> {
                _state.update { it.copy(error = null, isLoading = true) }
                loadMovie(argMoviesId)
            }

        }

    }

    private fun openTrailer(argMoviesId: String) {

    }



    private fun loadMovie(argMoviesId: String){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true)  }

            val detailsDeferred = async { runCatching { movieRepository.fetchMovieById(argMoviesId) } }
            val trailersDeferred = async { runCatching { movieRepository.fetchMovieTrailerById(argMoviesId) } }
            val movieImagesDeferred = async { runCatching { movieRepository.fetchMovieImagesById(argMoviesId) } }
            val castDeferred = async { runCatching { movieRepository.fetchMovieCastById(argMoviesId) } }


            val detailsRes = detailsDeferred.await()
            val trailersRes = trailersDeferred.await()
            val movieImagesRes =movieImagesDeferred.await()
            val castRes = castDeferred.await()

            if(detailsRes.isSuccess){
                val movieDetails = detailsRes.getOrNull()

                val trailers = trailersRes.getOrNull()?: emptyList()

                //Napier.d(tag = "API_DEBUG") { "Stiglo ukupno videa: ${trailers.size}" }


                val mainTrailer = trailers.firstOrNull {
                    it.official && it.type.equals("Trailer", ignoreCase = true)
                } ?: trailers.firstOrNull {
                    it.type.equals("Trailer", ignoreCase = true)
                } ?: trailers.firstOrNull {
                    it.official
                } ?: trailers.firstOrNull()
                val movieImages = movieImagesRes.getOrNull()
                val cast = castRes.getOrNull()?: emptyList()

                /*
                if (mainTrailer != null) {
                    Napier.d(tag = "API_DEBUG") { "Uspešno odabran trailer: ${mainTrailer.name} (Key: ${mainTrailer.key})" }
                } else {
                    Napier.w(tag = "API_DEBUG") { "Nije pronađen nijedan adekvatan video za prikaz." }
                }*/


                _state.update {
                    it.copy(
                        data = movieDetails,
                        trailer = mainTrailer,
                        movieImages = movieImages,
                        cast = cast,
                        isLoading = false, error = null
                    )
                }

            }else{
                val errorThrowable = detailsRes.exceptionOrNull()
                val userFriendlyMessage = errorThrowable?.toUserMessage() ?: "Loading error"

                Napier.e(tag = "API_DEBUG", throwable = errorThrowable) { "Loading Error" }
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