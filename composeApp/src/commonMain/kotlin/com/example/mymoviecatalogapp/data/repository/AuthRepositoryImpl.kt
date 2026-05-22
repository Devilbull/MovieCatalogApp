package com.example.mymoviecatalogapp.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.mymoviecatalogapp.data.api.AuthApi
import com.example.mymoviecatalogapp.data.model.userDTO.AuthResponse
import com.example.mymoviecatalogapp.data.model.userDTO.LoginRequest
import com.example.mymoviecatalogapp.data.model.userDTO.SignUpRequest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val dataStore: DataStore<Preferences>
) : AuthRepository {

    private val TOKENS_KEY = stringPreferencesKey("auth_token")


    override suspend fun signUp(request: SignUpRequest): AuthResponse {
        val response = authApi.signUpUser(request)
        saveToken(response.token)
        return response
    }

    override suspend fun login(request: LoginRequest): AuthResponse {
        val response = authApi.loginUser(request)
        saveToken(response.token)

        return response
    }


    private suspend fun saveToken(token: String) {
        dataStore.edit { preferences ->
            preferences[TOKENS_KEY] = token
        }
    }

    suspend fun logout(){
        dataStore.edit { it.remove(TOKENS_KEY) }
    }

    override suspend fun getToken(): String? {
        return dataStore.data.map { it[TOKENS_KEY] }.firstOrNull()
    }
}