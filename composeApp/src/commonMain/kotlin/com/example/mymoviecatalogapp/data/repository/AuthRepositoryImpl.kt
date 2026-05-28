package com.example.mymoviecatalogapp.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.mymoviecatalogapp.data.api.AuthApi
import com.example.mymoviecatalogapp.data.api.UserApi
import com.example.mymoviecatalogapp.data.model.userDTO.AuthResponse
import com.example.mymoviecatalogapp.data.model.userDTO.ErrorDTO
import com.example.mymoviecatalogapp.data.model.userDTO.LoginRequest
import com.example.mymoviecatalogapp.data.model.userDTO.SignUpRequest
import com.example.mymoviecatalogapp.data.model.userDTO.UserDTO
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val userApi: UserApi,
    private val dataStore: DataStore<Preferences>
) : AuthRepository {

    private val TOKENS_KEY = stringPreferencesKey("auth_token")


    override suspend fun signUp(request: SignUpRequest): AuthResponse {
        val response: HttpResponse = authApi.signUpUser(request)
        if(response.status.isSuccess()){
            val authResp = response.body<AuthResponse>()
            saveToken(authResp.token)
            return authResp
        }else{
            val error = response.body<ErrorDTO>()
            throw Exception(error.message)
        }

    }

    override suspend fun login(request: LoginRequest): AuthResponse {
        val response: HttpResponse = authApi.loginUser(request)

        if(response.status.isSuccess()){
            val authResp = response.body<AuthResponse>()
            saveToken(authResp.token)
            return authResp
        }else{
            val error = response.body<ErrorDTO>()
            throw Exception(error.message)
        }
    }

    override suspend fun getUserProfile(): UserDTO {
        return userApi.getUserProfile()
    }

    private suspend fun saveToken(token: String) {
        dataStore.edit { preferences ->
            preferences[TOKENS_KEY] = token
        }
    }

    override suspend fun logout(){
        dataStore.edit {
            it.clear()
        }
    }

    override suspend fun getToken(): String? {
        return dataStore.data.first()[TOKENS_KEY]
    }
}