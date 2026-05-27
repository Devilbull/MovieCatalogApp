package com.example.mymoviecatalogapp.data.api

import com.example.mymoviecatalogapp.data.model.userDTO.AuthResponse
import com.example.mymoviecatalogapp.data.model.userDTO.LoginRequest
import com.example.mymoviecatalogapp.data.model.userDTO.SignUpRequest
import com.example.mymoviecatalogapp.data.model.userDTO.UserDTO
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Headers
import de.jensklingenberg.ktorfit.http.POST
import io.ktor.client.statement.HttpResponse

interface AuthApi{
    @Headers("Content-Type: application/json")
    @POST("auth/signup")
    suspend fun signUpUser(@Body request: SignUpRequest) : HttpResponse
    @Headers("Content-Type: application/json")
    @POST("auth/login")
    suspend fun loginUser(@Body request: LoginRequest) : HttpResponse

    @GET("me")
    suspend fun getUserProfile(): UserDTO
}