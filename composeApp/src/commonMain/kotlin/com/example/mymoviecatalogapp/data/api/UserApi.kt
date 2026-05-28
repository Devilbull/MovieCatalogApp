package com.example.mymoviecatalogapp.data.api

import com.example.mymoviecatalogapp.data.model.userDTO.UserDTO
import de.jensklingenberg.ktorfit.http.GET

interface UserApi {

    @GET("me")
    suspend fun getUserProfile(): UserDTO
}