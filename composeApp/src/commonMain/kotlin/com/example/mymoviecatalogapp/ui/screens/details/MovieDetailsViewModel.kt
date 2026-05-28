package com.example.mymoviecatalogapp.ui.screens.details


import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import com.example.mymoviecatalogapp.ui.common.toUserMessage
import com.example.mymoviecatalogapp.ui.navigation.movieIdOrThrow
import io.github.aakira.napier.Napier
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch

class MovieDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val movieRepository: MovieRepository
) : ViewModel() {
    private val _state = MutableStateFlow(MovieDetailsContract.UiState())
    val state = _state.asStateFlow()
    private val argMoviesId = savedStateHandle.movieIdOrThrow

    private fun setState(reducer: MovieDetailsContract.UiState.() -> MovieDetailsContract.UiState){
        _state.getAndUpdate(reducer)
    }

    private val events = MutableSharedFlow<MovieDetailsContract.Intent>()

    fun setEvent(event: MovieDetailsContract.Intent) = viewModelScope.launch {
        events.emit(event)
    }



    init{
        observeEvents()
        setEvent(MovieDetailsContract.Intent.LoadMovie)
    }

    private fun observeEvents() {
        viewModelScope.launch {
            events.collect {
                intent ->
                when(intent){
                    is MovieDetailsContract.Intent.LoadMovie -> loadMovie(argMoviesId)
                    is MovieDetailsContract.Intent.OpenTrailer -> openTrailer(argMoviesId)
                    is MovieDetailsContract.Intent.Retry -> {
                        setState {
                            copy(error = null, isLoading = true)
                        }
                        loadMovie(argMoviesId)
                    }
                    is MovieDetailsContract.Intent.Favorite ->{
                        addMovieToFavorite(argMoviesId)
                    }
                    is MovieDetailsContract.Intent.WatchLater ->{
                        addMovieToWatchLater(argMoviesId)
                    }

                }
            }
        }
    }

    private fun addMovieToWatchLater(argMoviesId: String) {
        viewModelScope.launch {
            val movieWatchLaterStatus = _state.value.isForWatchLater
            val nextMovieStatus = !movieWatchLaterStatus
            try {
                movieRepository.toggleWatchlist(argMoviesId,nextMovieStatus)

                setState {
                    copy( isForWatchLater = nextMovieStatus ,error = null)
                }

            }catch (e: Exception){
                setState  {
                    copy(isLoading = false, error = e)
                }
            }
        }
    }

    private fun addMovieToFavorite(argMoviesId: String) {
        viewModelScope.launch {
            val movieFavStatus = _state.value.isFavorite
            val nextMovieStatus = !movieFavStatus
            try {
                movieRepository.toggleFavorite(argMoviesId,nextMovieStatus)

                setState {
                    copy( isFavorite = nextMovieStatus ,error = null)
                }

            }catch (e: Exception){
                setState  {
                    copy(isLoading = false, error = e)
                }
            }
        }
    }


    private fun openTrailer(argMoviesId: String) {


    }



    private fun loadMovie(argMoviesId: String){
        viewModelScope.launch {
            setState {
                copy(isLoading = true)
            }

            val detailsDeferred = async { runCatching { movieRepository.fetchMovieById(argMoviesId) } }
            val trailersDeferred = async { runCatching { movieRepository.fetchMovieTrailerById(argMoviesId) } }
            val movieImagesDeferred = async { runCatching { movieRepository.fetchMovieImagesById(argMoviesId) } }
            val castDeferred = async { runCatching { movieRepository.fetchMovieCastById(argMoviesId) } }


            val detailsRes = detailsDeferred.await()
            val trailersRes = trailersDeferred.await()
            val movieImagesRes =movieImagesDeferred.await()
            val castRes = castDeferred.await()

            launch {
                movieRepository.getFavoriteMovies().collect { favoriteList ->
                    val isCurrentlyFav = favoriteList.any {
                        it.imdbId == argMoviesId
                    }
                    setState {
                        copy(isFavorite = isCurrentlyFav)
                    }
                }
            }

            launch {
                movieRepository.getWatchLaterMovies().collect { watchLaterList ->
                    val isCurrentlyWatchlist = watchLaterList.any {
                        it.imdbId == argMoviesId
                    }
                    setState {
                        copy(isForWatchLater = isCurrentlyWatchlist)
                    }
                }
            }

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




                setState {
                    copy(
                        data = movieDetails,
                        trailer = mainTrailer,
                        movieImages = movieImages,
                        cast = cast,
                        isLoading = false,
                        error = null
                    )
                }

            }else{

                val cachedMovie = movieRepository.getLocalMovieDetails(argMoviesId)

                if(cachedMovie != null){
                    setState {
                        copy(
                            data = cachedMovie,
                            trailer = null,
                            movieImages = null,
                            cast = emptyList(),
                            isLoading = false,
                            error = null
                        )
                    }
                }else{
                    val errorThrowable = detailsRes.exceptionOrNull()
                    val userFriendlyMessage = errorThrowable?.toUserMessage() ?: "Loading error"

                    Napier.e(tag = "API_DEBUG", throwable = errorThrowable) { "Loading Error" }
                    setState {
                        copy(
                            isLoading = false,
                            error = Exception(userFriendlyMessage)
                        )
                    }
                }



            }



        }
    }
}