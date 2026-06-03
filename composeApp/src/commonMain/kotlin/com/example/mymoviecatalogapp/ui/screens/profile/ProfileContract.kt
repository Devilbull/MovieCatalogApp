package com.example.mymoviecatalogapp.ui.screens.profile

import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.data.model.quiz.QuizScore
import com.example.mymoviecatalogapp.data.model.userDTO.UserDTO

interface ProfileContract {
    data class UiState(
        val favMovies: List<MovieItem> = emptyList(),
        val watchLaterMovies: List<MovieItem> = emptyList(),
        val user: UserDTO? = null,
        val favoriteCount: Int = 0,
        val watchlistCount: Int = 0,
        val isLoading: Boolean = false,
        val error: Throwable? = null,
        val isLoggedOut: Boolean = false,
        val highScore: Double = 0.0,
        val quizPlayed: Int = 0,
        val quizHistory: List<QuizScore> = emptyList(),
    )

    sealed interface Intent {
        data object LoadProfileInfo : Intent
        data object Logout : Intent
        data class RemoveFavorite(val movieId: String) : Intent
        data class RemoveWatchlist(val movieId: String) : Intent
    }
}