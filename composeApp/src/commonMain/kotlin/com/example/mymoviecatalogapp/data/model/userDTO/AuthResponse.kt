package com.example.mymoviecatalogapp.data.model.userDTO

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(
    @SerialName("access_token")
    val token: String
)
