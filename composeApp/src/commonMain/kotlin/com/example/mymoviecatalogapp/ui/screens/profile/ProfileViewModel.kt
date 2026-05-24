package com.example.mymoviecatalogapp.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymoviecatalogapp.data.repository.AuthRepository
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch

class ProfileViewModel (
    private val authRepository: AuthRepository,
    private val movieRepository: MovieRepository,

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
                }
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            try {
                authRepository.logout()

                setState {
                    copy(isLoggedOut = true, error = null)
                }

            }catch (e: Exception){
                setState  {
                    copy(isLoading = false, error = e)
                }
            }
        }
    }

    private fun fetchProfileInfo() {
        viewModelScope.launch {


            setState {
                copy(isLoading = true)
            }

            try{
               val profile = authRepository.getUserProfile()

               setState {
                   copy(user = profile, error = null)
               }

               launch {
                   movieRepository.getFavoriteMovies().collect {
                       fav ->
                       setState {
                           copy(favoriteCount = fav.size, error = null)
                       }
                   }
               }

               launch {
                   movieRepository.getWatchLaterMovies().collect {
                       movies ->
                       setState {
                           copy(watchlistCount = movies.size, error = null)
                       }
                   }
               }

               setState { copy(isLoading = false, error = null) }

            }catch (e: Exception){
                setState  {
                    copy(isLoading = false, error = e)
                }
            }


        }
    }


}