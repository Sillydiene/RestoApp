
package com.example.restoapp

data class Restaurant(
    val placeId: String,
    val name: String,
    val address: String,
    val rating: Double?,
    val userRatingsTotal: Int?,
    val types: List<String>,
    val latitude: Double,
    val longitude: Double
)
