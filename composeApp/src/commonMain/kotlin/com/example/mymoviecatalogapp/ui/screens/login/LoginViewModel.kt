package com.example.mymoviecatalogapp.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch

class LoginViewModel(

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
                    }
                }
            }
        }
    }

}