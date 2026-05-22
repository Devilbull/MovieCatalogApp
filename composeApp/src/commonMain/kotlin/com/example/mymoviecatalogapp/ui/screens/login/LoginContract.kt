package com.example.mymoviecatalogapp.ui.screens.login

interface LoginContract {

    data class UiState(
        //val users: List<User> = emptyList()
        val username: String = "",
        val password: String = "",
        val isLoading: Boolean = false,
        val error: String? = null,
        val isSuccess: Boolean = false
    )

    sealed interface Intent {
        data class UsernameChanged(val text: String) : Intent
        data class PasswordChanged(val text: String) : Intent
        data object LoggedIn : Intent
    }

}