package com.example.mymoviecatalogapp.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymoviecatalogapp.data.model.userDTO.LoginRequest
import com.example.mymoviecatalogapp.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(value = LoginContract.UiState())
    val state = _state.asStateFlow()

    private fun setState(reducer: LoginContract.UiState.() -> LoginContract.UiState){
        _state.getAndUpdate(reducer)
    }
    private val events = MutableSharedFlow<LoginContract.Intent>()

    fun setEvent(event: LoginContract.Intent) = viewModelScope.launch {
        events.emit(value = event)
    }

    init{
       observeEvents()
    }

    private fun observeEvents(){
        viewModelScope.launch {
            events.collect {
                intent ->
                when(intent){
                    is LoginContract.Intent.UsernameChanged -> {
                        setState {
                            copy(username = intent.text)
                        }
                    }
                    is LoginContract.Intent.PasswordChanged -> {
                        setState {
                            copy(password = intent.text)
                        }
                    }
                    is LoginContract.Intent.LoggedIn -> {
                        //tek ce radis
                        loginUser()
                    }
                }
            }
        }
    }

    private fun loginUser() {
        viewModelScope.launch {
            val current = _state.value

            if (current.username.isBlank() || current.password.isBlank()) {
                setState { copy(error = "Username and password is a required field") }
                return@launch
            }

            setState  {
                copy(isLoading = true, error = null)
            }

            try{
                val req = LoginRequest(
                    username = current.username,
                    password = current.password
                )

                authRepository.login(req)


                setState {
                    copy(isLoading = false, isSuccess = true)
                }
            }catch (e: Exception){
                setState  {
                    copy(isLoading = false, error = e.message ?: "Unknown error")
                }
            }
        }
    }

}