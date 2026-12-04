
package com.example.restoapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun FavoritesScreen(onBack: () -> Unit) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val orange = Color(0xFFFF783E)
    val background = Color(0xFFFFF7F2)

    val repository = remember {
        RestaurantRepository(context)
    }

    var favorites by remember {
        mutableStateOf<List<Favorite>>(emptyList())
    }

    var restaurantDetails by remember {
        mutableStateOf<Map<String, Restaurant>>(emptyMap())
    }

    var selectedFavorite by remember {
        mutableStateOf<Favorite?>(null)
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var isDeleting by remember {
        mutableStateOf(false)
    }

    var loadError by remember {
        mutableStateOf(false)
    }

    var message by remember {
        mutableStateOf("")
    }

    // Charger les favoris et leurs informations
    LaunchedEffect(Unit) {

        try {

            favorites = FavoritesRepository.getFavorites()

            val details = mutableMapOf<String, Restaurant>()

            favorites.forEach { favorite ->

                try {

                    val restaurant = repository.getRestaurantById(
                        favorite.placeId
                    )

                    if (restaurant != null) {
                        details[favorite.placeId] = restaurant
                    }

                } catch (e: CancellationException) {
                    throw e

                } catch (e: Exception) {
                    // Continuer même si un restaurant est indisponible.
                }
            }

            restaurantDetails = details

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            loadError = true
            message = "Impossible de charger les favoris."

        } finally {

            isLoading = false
        }
    }

    // Supprimer un favori
    fun deleteFavorite(favorite: Favorite) {

        scope.launch {

            isDeleting = true
            message = ""

            try {

                FavoritesRepository.removeFavorite(
                    favorite.placeId
                )

                favorites = favorites.filter {
                    it.placeId != favorite.placeId
                }

                restaurantDetails =
                    restaurantDetails - favorite.placeId

                selectedFavorite = null

                message = "Restaurant supprimé des favoris."

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                message = "Erreur de suppression."

            } finally {

                isDeleting = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "♥",
            color = orange,
            fontSize = 55.sp
        )

        Text(
            text = if (selectedFavorite == null)
                "Mes favoris"
            else
                "Détails du restaurant",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF292421)
        )

        Text(
            text = if (selectedFavorite == null)
                "Retrouvez vos restaurants préférés"
            else
                "Informations du restaurant",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        // Chargement
        if (isLoading) {

            CircularProgressIndicator(color = orange)

            Spacer(modifier = Modifier.height(12.dp))

            Text("Chargement de vos restaurants...")

        } else if (loadError) {

            Text(
                text = message,
                color = Color.Red
            )

        } else if (selectedFavorite != null) {

            // ==================================
            // FICHE DÉTAILLÉE DU FAVORI
            // ==================================

            val favorite = selectedFavorite!!
            val restaurant = restaurantDetails[favorite.placeId]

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
                        text = restaurant?.name
                            ?: "Restaurant indisponible",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF292421)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    if (restaurant != null) {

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

                    } else {

                        Text(
                            text = "Les informations de ce restaurant ne sont pas disponibles actuellement.",
                            color = Color.Gray
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Supprimer le favori
                    OutlinedButton(
                        onClick = {
                            deleteFavorite(favorite)
                        },
                        enabled = !isDeleting,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(13.dp)
                    ) {

                        Text(
                            text = if (isDeleting)
                                "Suppression..."
                            else
                                "♥ Supprimer des favoris",
                            color = Color.Red
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            // Retour à la liste
            TextButton(
                onClick = {
                    selectedFavorite = null
                    message = ""
                }
            ) {

                Text(
                    text = "← Retour aux favoris",
                    color = orange,
                    fontWeight = FontWeight.Bold
                )
            }

        } else if (favorites.isEmpty()) {

            // ==================================
            // AUCUN FAVORI
            // ==================================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(30.dp),

                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "♡",
                        fontSize = 55.sp,
                        color = orange
                    )

                    Text(
                        text = "Aucun favori",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Vos restaurants favoris apparaîtront ici.",
                        color = Color.Gray
                    )
                }
            }

        } else {

            // ==================================
            // LISTE DES FAVORIS
            // ==================================

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {

                items(
                    items = favorites,
                    key = { it.placeId }
                ) { favorite ->

                    val restaurant =
                        restaurantDetails[favorite.placeId]

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedFavorite = favorite
                                message = ""
                            },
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
                                text = restaurant?.name
                                    ?: "Restaurant indisponible",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF292421)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            if (restaurant != null) {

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
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Voir les détails →",
                                color = orange,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Message de confirmation
        if (message.isNotEmpty() && !loadError) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                color = Color(0xFF292421),
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        // Retour à l'accueil
        TextButton(
            onClick = onBack,
            enabled = !isDeleting
        ) {

            Text(
                text = "← Retour à l'accueil",
                color = orange,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
