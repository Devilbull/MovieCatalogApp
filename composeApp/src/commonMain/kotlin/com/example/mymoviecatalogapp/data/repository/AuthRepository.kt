package com.example.mymoviecatalogapp.data.repository

import com.example.mymoviecatalogapp.data.model.userDTO.AuthResponse
import com.example.mymoviecatalogapp.data.model.userDTO.LoginRequest
import com.example.mymoviecatalogapp.data.model.userDTO.SignUpRequest

interface AuthRepository {

    suspend fun signUp(request: SignUpRequest): AuthResponse

    suspend fun login(request: LoginRequest) : AuthResponse

    suspend fun getToken(): String?
}