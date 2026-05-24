package com.example.mymoviecatalogapp.data.model.userDTO

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDTO(
    @SerialName("id")
    val id: Int,
    @SerialName("full_name")
    val name: String,
    @SerialName("username")
    val username: String,
)
