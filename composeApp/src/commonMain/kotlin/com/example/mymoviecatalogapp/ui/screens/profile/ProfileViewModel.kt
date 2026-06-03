package com.example.mymoviecatalogapp.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymoviecatalogapp.data.repository.AuthRepository
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import com.example.mymoviecatalogapp.data.repository.QuizRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch

class ProfileViewModel (
    private val authRepository: AuthRepository,
    private val movieRepository: MovieRepository,
    private val quizRepository: QuizRepository,
): ViewModel(){
    private val _state = MutableStateFlow(value = ProfileContract.UiState())

    val state = _state.asStateFlow()

    private fun setState(reducer: ProfileContract.UiState.() -> ProfileContract.UiState){
        _state.getAndUpdate(reducer)
    }

    private val events = MutableSharedFlow<ProfileContract.Intent>()

    fun setEvent(event: ProfileContract.Intent) = viewModelScope.launch {
        events.emit(value = event)
    }

    init {
        observeEvents()
        observeLocalDatabase()

    }

    private fun observeLocalDatabase() {
        viewModelScope.launch {
            movieRepository.getFavoriteMovies().collect {
                    fav ->
                setState {
                    copy(
                        favMovies = fav,
                        favoriteCount = fav.size,
                    )
                }
            }
        }

        viewModelScope.launch {
            movieRepository.getWatchLaterMovies().collect {
                    movies ->
                setState {
                    copy(
                        watchLaterMovies = movies,
                        watchlistCount = movies.size,
                    )
                }
            }
        }

        viewModelScope.launch {
            quizRepository.getQuizHighScore().collect {
                score ->
                setState {
                    copy(
                        highScore = score ?: 0.0
                    )
                }
            }
        }
        viewModelScope.launch {
            quizRepository.getAllQuizScores().collect {
                    quizzes ->
                setState {
                    copy(
                        quizPlayed = quizzes.size,
                        quizHistory = quizzes,
                    )
                }
            }
        }


    }

    private fun observeEvents() {
        viewModelScope.launch {
            events.collect {
                intent ->
                when(intent){
                    is ProfileContract.Intent.LoadProfileInfo -> {
                        fetchProfileInfo()
                    }
                    is ProfileContract.Intent.Logout -> {
                        logout()
                    }
                    is ProfileContract.Intent.RemoveFavorite -> {
                        viewModelScope.launch {
                            try {
                                movieRepository.toggleFavorite(intent.movieId, false)
                            } catch (e: Exception) {
                                setState { copy(error = e) }
                            }
                        }
                    }
                    is ProfileContract.Intent.RemoveWatchlist -> {
                        viewModelScope.launch {
                            try {
                                movieRepository.toggleWatchlist(intent.movieId, false)
                            } catch (e: Exception) {
                                setState { copy(error = e) }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            try {

                setState {
                    copy(
                        isLoading = true,
                    )
                }

                authRepository.logout()

                movieRepository.clearFavaAndWatchLater()

                setState {
                    copy(
                        isLoggedOut = true,
                        isLoading =  false,

                    )
                }

            }catch (e: Exception){
                setState  {
                    copy(
                        isLoading = false,
                        error = e,
                    )
                }
            }
        }
    }

    private fun fetchProfileInfo() {
        viewModelScope.launch {
            //movieRepository.clearFavaAndWatchLater()

            setState {
                copy(
                    isLoading = true,
                    error = null,
                )
            }

            try{
               val profile = authRepository.getUserProfile()


               setState {
                   copy(
                       user = profile,
                       error = null,
                   )
               }

               movieRepository.syncFavAndWatchLaterLists()





               setState {
                   copy(
                       isLoading = false,
                       error = null,
                   )
               }

            }catch (e: Exception){
                if(e.message?.contains("Unable to resolve host") == true){
                    setState {
                        copy(
                            isLoading = false,
                            error = null,
                        )
                    }
                }else{
                    setState  {
                        copy(
                            isLoading = false,
                            error = e,
                        )
                    }
                }

            }


        }
    }


}