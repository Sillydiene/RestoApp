
package com.example.restoapp

import android.content.Context
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.CircularBounds
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.SearchNearbyRequest
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.google.android.libraries.places.api.net.FetchPlaceRequest

class RestaurantRepository(context: Context) {

    private val placesClient = Places.createClient(context)


    suspend fun getRestaurantById(placeId: String): Restaurant? =
        suspendCancellableCoroutine { continuation ->

            val fields = listOf(
                Place.Field.ID,
                Place.Field.DISPLAY_NAME,
                Place.Field.FORMATTED_ADDRESS,
                Place.Field.RATING,
                Place.Field.USER_RATING_COUNT,
                Place.Field.TYPES,
                Place.Field.LOCATION
            )

            val request = FetchPlaceRequest.newInstance(
                placeId,
                fields
            )

            placesClient.fetchPlace(request)
                .addOnSuccessListener { response ->

                    val place = response.place
                    val coordinates = place.location
                    val name = place.displayName

                    val restaurant = if (
                        coordinates != null && name != null
                    ) {
                        Restaurant(
                            placeId = place.id ?: placeId,
                            name = name,
                            address = place.formattedAddress
                                ?: "Adresse non disponible",
                            rating = place.rating,
                            userRatingsTotal = place.userRatingCount,
                            types = place.placeTypes ?: emptyList(),
                            latitude = coordinates.latitude,
                            longitude = coordinates.longitude
                        )
                    } else {
                        null
                    }

                    if (continuation.isActive) {
                        continuation.resume(restaurant)
                    }
                }
                .addOnFailureListener { exception ->

                    if (continuation.isActive) {
                        continuation.resumeWithException(exception)
                    }
                }
        }


    suspend fun searchNearby(
        latitude: Double,
        longitude: Double,
        radius: Double = 5000.0
    ): List<Restaurant> = suspendCancellableCoroutine { continuation ->

        val location = LatLng(latitude, longitude)
        val bounds = CircularBounds.newInstance(location, radius)

        val fields = listOf(
            Place.Field.ID,
            Place.Field.DISPLAY_NAME,
            Place.Field.FORMATTED_ADDRESS,
            Place.Field.RATING,
            Place.Field.USER_RATING_COUNT,
            Place.Field.TYPES,
            Place.Field.LOCATION
        )

        val request = SearchNearbyRequest.builder(
            bounds,
            fields
        )
            .setIncludedTypes(listOf("restaurant"))
            .setMaxResultCount(20)
            .setRankPreference(
                SearchNearbyRequest.RankPreference.DISTANCE
            )
            .build()

        placesClient.searchNearby(request)
            .addOnSuccessListener { response ->

                val restaurants = response.places.mapNotNull { place ->

                    val id = place.id ?: return@mapNotNull null
                    val name = place.displayName ?: return@mapNotNull null
                    val coordinates = place.location
                        ?: return@mapNotNull null

                    Restaurant(
                        placeId = id,
                        name = name,
                        address = place.formattedAddress
                            ?: "Adresse non disponible",
                        rating = place.rating,
                        userRatingsTotal = place.userRatingCount,
                        types = place.placeTypes ?: emptyList(),
                        latitude = coordinates.latitude,
                        longitude = coordinates.longitude
                    )
                }

                if (continuation.isActive) {
                    continuation.resume(restaurants)
                }
            }
            .addOnFailureListener { exception ->

                if (continuation.isActive) {
                    continuation.resumeWithException(exception)
                }
            }
    }
}
