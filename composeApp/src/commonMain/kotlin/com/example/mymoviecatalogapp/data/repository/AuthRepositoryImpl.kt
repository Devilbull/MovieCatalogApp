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
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val userApi: UserApi,
    private val dataStore: DataStore<Preferences>
) : AuthRepository {

    private val FULL_NAME_KEY = stringPreferencesKey("user_full_name")
    private val USERNAME_KEY = stringPreferencesKey("user_username")
    private val TOKENS_KEY = stringPreferencesKey("auth_token")


    override suspend fun signUp(request: SignUpRequest): AuthResponse {
        val response: HttpResponse = authApi.signUpUser(request)
        if(response.status.isSuccess()){
            val authResp = response.body<AuthResponse>()
            saveToken(authResp.token)
            saveLocalUser(request.name,request.username)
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

            try {
                val profile = userApi.getUserProfile()
                saveLocalUser(profile.name, profile.username)
            } catch (e: Exception) {
                if (e is io.ktor.client.plugins.ResponseException && e.response.status == HttpStatusCode.Unauthorized) {
                    throw e
                }
                e.printStackTrace()
            }

            return authResp
        }else{
            val error = response.body<ErrorDTO>()
            throw Exception(error.message)
        }
    }

    override suspend fun getUserProfile(): UserDTO {
        return try{
            val profile = userApi.getUserProfile()
            saveLocalUser(profile.name, profile.username)
            profile
        }catch(e: Exception){
            val pref = dataStore.data.first()
            val savedName = pref[FULL_NAME_KEY]
            val savedUsername = pref[USERNAME_KEY]

            if (savedName != null && savedUsername != null) {
                UserDTO(id = 0, name = savedName, username = savedUsername)
            } else {
                throw e
            }
        }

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

    private suspend fun saveLocalUser(name: String, username: String) {
        dataStore.edit { preferences ->
            preferences[FULL_NAME_KEY] = name
            preferences[USERNAME_KEY] = username
        }
    }

    override suspend fun getToken(): String? {
        return dataStore.data.first()[TOKENS_KEY]
    }
}