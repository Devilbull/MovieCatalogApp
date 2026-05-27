package com.example.mymoviecatalogapp.data.model.userDTO

import kotlinx.serialization.Serializable

@Serializable
data class ErrorDTO(
    val error: String,
    val httpCode: Int,
    val message: String
)
