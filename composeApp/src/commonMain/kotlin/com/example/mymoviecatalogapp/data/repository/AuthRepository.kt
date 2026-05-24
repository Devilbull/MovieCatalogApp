package com.example.mymoviecatalogapp.data.repository

import com.example.mymoviecatalogapp.data.model.userDTO.AuthResponse
import com.example.mymoviecatalogapp.data.model.userDTO.LoginRequest
import com.example.mymoviecatalogapp.data.model.userDTO.SignUpRequest
import com.example.mymoviecatalogapp.data.model.userDTO.UserDTO

interface AuthRepository {

    suspend fun signUp(request: SignUpRequest): AuthResponse

    suspend fun login(request: LoginRequest) : AuthResponse

    suspend fun getToken(): String?

    suspend fun getUserProfile(): UserDTO

    suspend fun logout()
}