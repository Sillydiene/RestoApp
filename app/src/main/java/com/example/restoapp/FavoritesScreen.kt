package com.example.restoapp

import androidx.compose.foundation.background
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable
fun FavoritesScreen(onBack: () -> Unit) {

    val orange = Color(0xFFFF783E)
    val background = Color(0xFFFFF7F2)

    val scope = rememberCoroutineScope()

    var favorites by remember {
        mutableStateOf<List<Favorite>>(emptyList())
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

    // Récupérer les favoris depuis Supabase
    LaunchedEffect(Unit) {

        try {

            favorites = FavoritesRepository.getFavorites()

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            loadError = true
            message = "Impossible de charger les favoris."

        } finally {

            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "♥",
            color = orange,
            fontSize = 60.sp
        )

        Text(
            text = "Mes favoris",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF292421)
        )

        Text(
            text = "Retrouvez vos restaurants préférés",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        // Chargement des données
        if (isLoading) {

            CircularProgressIndicator(color = orange)

        } else if (loadError) {

            Text(
                text = "Liste des favoris indisponible.",
                color = Color.Red
            )

        } else if (favorites.isEmpty()) {

            // Affichage lorsque la liste est vide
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

                    horizontalAlignment =
                        Alignment.CenterHorizontally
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

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = "Vos restaurants favoris apparaîtront ici.",
                        color = Color.Gray
                    )
                }
            }

        } else {

            // Afficher les restaurants favoris
            LazyColumn(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(15.dp)
            ) {

                items(favorites) { favorite ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(20.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),

                        elevation =
                            CardDefaults.cardElevation(4.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {

                            Text(
                                text = "Restaurant favori",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            // Identifiant Google Places
                            Text(
                                text = "Identifiant : ${favorite.placeId}",
                                color = Color.Gray,
                                fontSize = 13.sp
                            )

                            Spacer(
                                modifier = Modifier.height(15.dp)
                            )

                            // Supprimer un restaurant des favoris
                            OutlinedButton(

                                enabled = !isDeleting,

                                onClick = {

                                    isDeleting = true
                                    message = ""

                                    scope.launch {

                                        try {

                                            FavoritesRepository
                                                .removeFavorite(
                                                    favorite.placeId
                                                )

                                            // Actualiser la liste
                                            favorites =
                                                FavoritesRepository
                                                    .getFavorites()

                                            message =
                                                "Favori supprimé avec succès !"

                                        } catch (e: CancellationException) {

                                            throw e

                                        } catch (e: Exception) {

                                            message =
                                                "Erreur de suppression."

                                        } finally {

                                            isDeleting = false
                                        }
                                    }
                                },

                                modifier = Modifier.fillMaxWidth(),

                                shape = RoundedCornerShape(13.dp)

                            ) {

                                Text(
                                    text = "Supprimer des favoris",
                                    color = Color.Red
                                )
                            }
                        }
                    }
                }
            }
        }

        // Afficher les messages
        if (message.isNotEmpty()) {

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            Text(
                text = message,
                color = Color(0xFF292421)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Retour à la page d'accueil
        TextButton(
            onClick = onBack,
            enabled = !isDeleting
        ) {

            Text(
                text = "Retour à l'accueil",
                color = orange
            )
        }
    }
}