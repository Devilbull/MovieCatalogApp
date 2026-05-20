package com.example.mymoviecatalogapp.ui.screens.signUp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch

class SignUpViewModel(

) : ViewModel() {

    private val _state = MutableStateFlow(value = SignUpContract.UiState())
    val state = _state.asStateFlow()

    private fun setState(reducer: SignUpContract.UiState.() -> SignUpContract.UiState){
        _state.getAndUpdate(reducer)
    }

    private val events = MutableSharedFlow<SignUpContract.Intent>()

    fun setEvent(event: SignUpContract.Intent) = viewModelScope.launch {
        events.emit(value = event)
    }

    init {
        observeEvents()
    }

    private fun observeEvents(){
        viewModelScope.launch {
            events.collect {
                intent ->
                when(intent){
                    is SignUpContract.Intent.UsernameChanged -> {
                        setState {
                            copy(username = intent.text)
                        }
                    }
                    is SignUpContract.Intent.FullNameChanged -> {
                        setState {
                            copy(fullName = intent.text)
                        }
                    }
                    is SignUpContract.Intent.PasswordChanged -> {
                        setState {
                            copy(password = intent.text)
                        }
                    }
                    is SignUpContract.Intent.SignedIn -> {

                    }
                }
            }
        }
    }







}