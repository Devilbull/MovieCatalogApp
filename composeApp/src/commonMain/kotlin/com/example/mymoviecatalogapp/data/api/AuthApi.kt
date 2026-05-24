package com.example.mymoviecatalogapp.data.api

import com.example.mymoviecatalogapp.data.model.userDTO.AuthResponse
import com.example.mymoviecatalogapp.data.model.userDTO.LoginRequest
import com.example.mymoviecatalogapp.data.model.userDTO.SignUpRequest
import com.example.mymoviecatalogapp.data.model.userDTO.UserDTO
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Headers
import de.jensklingenberg.ktorfit.http.POST

interface AuthApi{
    @Headers("Content-Type: application/json")
    @POST("auth/signup")
    suspend fun signUpUser(@Body request: SignUpRequest) : AuthResponse
    @Headers("Content-Type: application/json")
    @POST("auth/login")
    suspend fun loginUser(@Body request: LoginRequest) : AuthResponse

    @GET("me")
    suspend fun getUserProfile(): UserDTO
}