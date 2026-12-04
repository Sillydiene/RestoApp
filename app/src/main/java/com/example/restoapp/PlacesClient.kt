
package com.example.restoapp

import android.content.Context
import com.google.android.libraries.places.api.Places

object PlacesClient {

    fun initialize(context: Context) {
        if (!Places.isInitialized()) {
            Places.initializeWithNewPlacesApiEnabled(
                context.applicationContext,
                BuildConfig.MAPS_API_KEY
            )
        }
    }
}
