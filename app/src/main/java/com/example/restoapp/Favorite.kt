package com.example.restoapp

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Favorite(

    val id: String? = null,

    @SerialName("user_id")
    val userId: String,

    @SerialName("place_id")
    val placeId: String,

    @SerialName("created_at")
    val createdAt: String? = null
)

