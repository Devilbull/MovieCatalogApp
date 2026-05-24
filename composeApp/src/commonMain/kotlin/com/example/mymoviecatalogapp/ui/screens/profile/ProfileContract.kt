package com.example.mymoviecatalogapp.ui.screens.profile

import com.example.mymoviecatalogapp.data.model.userDTO.UserDTO

interface ProfileContract {
    data class UiState(
        val user: UserDTO? = null,
        val favoriteCount: Int = 0,
        val watchlistCount: Int = 0,
        val isLoading: Boolean = false,
        val error: Throwable? = null,
        val isLoggedOut: Boolean = false
    )

    sealed interface Intent {
        data object LoadProfileInfo : Intent
        data object Logout : Intent
    }
}