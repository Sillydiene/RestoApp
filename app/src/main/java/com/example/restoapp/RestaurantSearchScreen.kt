
package com.example.restoapp

import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun RestaurantSearchScreen(onBack: () -> Unit) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val orange = Color(0xFFFF783E)
    val background = Color(0xFFFFF7F2)

    var address by remember { mutableStateOf("") }
    var restaurants by remember {
        mutableStateOf<List<Restaurant>>(emptyList())
    }

    var favoriteIds by remember {
        mutableStateOf<Set<String>>(emptySet())
    }

    var selectedRestaurant by remember {
        mutableStateOf<Restaurant?>(null)
    }

    var isLoading by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val repository = remember {
        RestaurantRepository(context)
    }

    // Fonction pour ajouter ou supprimer un favori
    fun toggleFavorite(restaurant: Restaurant) {
        scope.launch {
            isSaving = true
            message = ""

            try {
                if (restaurant.placeId in favoriteIds) {

                    FavoritesRepository.removeFavorite(
                        restaurant.placeId
                    )

                    favoriteIds = favoriteIds - restaurant.placeId
                    message = "Restaurant retiré des favoris."

                } else {

                    FavoritesRepository.addFavorite(
                        restaurant.placeId
                    )

                    favoriteIds = favoriteIds + restaurant.placeId
                    message = "Restaurant ajouté aux favoris."
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                message = "Impossible de modifier les favoris."

            } finally {
                isSaving = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .padding(20.dp)
    ) {

        // ==================================
        // PAGE DE DÉTAILS DU RESTAURANT
        // ==================================

        if (selectedRestaurant != null) {

            val restaurant = selectedRestaurant!!

            OutlinedButton(
                onClick = {
                    selectedRestaurant = null
                    message = ""
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(13.dp)
            ) {
                Text(
                    "← Retour aux résultats",
                    color = orange
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = restaurant.name,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF292421)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "Informations générales",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Adresse",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = restaurant.address,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Note moyenne",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${restaurant.rating ?: "Non disponible"} ★"
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Nombre d'avis",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${restaurant.userRatingsTotal ?: 0} avis"
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Types d'établissement",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = restaurant.types
                            .joinToString(", ")
                            .ifEmpty { "Non disponible" },
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Identifiant Google Places",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = restaurant.placeId,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    toggleFavorite(restaurant)
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(53.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = orange
                ),
                shape = RoundedCornerShape(13.dp)
            ) {

                Text(
                    text = if (restaurant.placeId in favoriteIds) {
                        "♥ Retirer des favoris"
                    } else {
                        "♡ Ajouter aux favoris"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = message,
                    color = Color(0xFF292421)
                )
            }

        } else {

            // ==================================
            // PAGE DE RECHERCHE
            // ==================================

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(13.dp)
            ) {
                Text(
                    "← Retour à l'accueil",
                    color = orange,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Trouver un restaurant",
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF292421)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Saisissez une ville.",
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ville ou adresse") },
                placeholder = {
                    Text("Ex. Montréal, Québec")
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {

                    if (address.isBlank()) {

                        message = "Veuillez saisir une ville."

                    } else {

                        scope.launch {

                            isLoading = true
                            message = ""
                            restaurants = emptyList()

                            try {

                                val geocoder = Geocoder(
                                    context,
                                    Locale.getDefault()
                                )

                                val results =
                                    geocoder.getFromLocationName(
                                        address,
                                        1
                                    )

                                val location = results?.firstOrNull()

                                if (location == null) {

                                    message = "Adresse introuvable."

                                } else {

                                    restaurants =
                                        repository.searchNearby(
                                            latitude = location.latitude,
                                            longitude = location.longitude,
                                            radius = 5000.0
                                        )

                                    favoriteIds =
                                        FavoritesRepository
                                            .getFavorites()
                                            .map { it.placeId }
                                            .toSet()

                                    if (restaurants.isEmpty()) {
                                        message =
                                            "Aucun restaurant trouvé dans ce rayon."
                                    }
                                }

                            } catch (e: CancellationException) {
                                throw e

                            } catch (e: Exception) {

                                message =
                                    "Erreur pendant la recherche : ${e.message}"

                            } finally {
                                isLoading = false
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = orange
                ),
                shape = RoundedCornerShape(14.dp),
                enabled = !isLoading
            ) {
                Text("Rechercher")
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {

                CircularProgressIndicator(
                    color = orange,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            if (message.isNotEmpty()) {

                Text(
                    text = message,
                    color = Color(0xFFB3261E)
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    restaurants,
                    key = { it.placeId }
                ) { restaurant ->

                    Card(
                        onClick = {
                            selectedRestaurant = restaurant
                            message = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(3.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = restaurant.name,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = restaurant.address,
                                color = Color.Gray,
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Note : ${restaurant.rating ?: "Non disponible"} ★"
                            )

                            Text(
                                text = "Avis : ${restaurant.userRatingsTotal ?: 0}"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedButton(
                                onClick = {
                                    toggleFavorite(restaurant)
                                },
                                enabled = !isSaving,
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                Text(
                                    text = if (
                                        restaurant.placeId in favoriteIds
                                    ) {
                                        "♥ Retirer des favoris"
                                    } else {
                                        "♡ Ajouter aux favoris"
                                    },
                                    color = orange
                                )
                            }

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = "Appuyez pour voir les détails →",
                                color = orange,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
