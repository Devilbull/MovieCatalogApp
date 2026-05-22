package com.example.mymoviecatalogapp.ui.screens.signUp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymoviecatalogapp.data.model.userDTO.SignUpRequest
import com.example.mymoviecatalogapp.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch

class SignUpViewModel(
    private val authRepository: AuthRepository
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
                        singUpUser()
                    }
                }
            }
        }
    }

    private fun singUpUser() {
        viewModelScope.launch {
            val current = _state.value

            if(checkUserInput(current)){
                return@launch
            }

            setState  {
                copy(isLoading = true)
            }

            try{
                val req = SignUpRequest(
                    name = current.fullName,
                    username = current.username,
                    password = current.password
                )

                authRepository.signUp(req)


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

    private fun checkUserInput(state: SignUpContract.UiState): Boolean{

        if(state.fullName.isEmpty() && (state.username.isEmpty() || state.password.isEmpty())){
            setState {
                copy(error = "All fields need to be filled")
            }
            return true
        }


        if(!state.username.matches(Regex("^[a-zA-Z0-9_]{3,}$"))){
            setState {
                copy(error = "Username must have more then 3 characters (letters, numbers, _)")
            }
            return true
        }

        if(state.password.length < 8) {
            setState {
                copy(error = "Password must be longer then 8 characters")
            }
            return true
        }

        if(state.fullName.isEmpty()){
            setState {
                copy(error = "Name is required field")
            }

            return true
        }




        return false
    }

}