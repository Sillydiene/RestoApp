package com.example.restoapp

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Profile(
    val id: String,

    @SerialName("full_name")
    val fullName: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null
)



