
package com.example.restoapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.restoapp.ui.theme.RestoAppTheme
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialisation de Google Places
        PlacesClient.initialize(this)

        setContent {

            val scope = rememberCoroutineScope()
            val auth = SupabaseClient.client.auth

            val orange = Color(0xFFFF783E)
            val background = Color(0xFFFFF7F2)

            var currentScreen by remember {
                mutableStateOf("loading")
            }

            var isLoading by remember {
                mutableStateOf(false)
            }

            var authError by remember {
                mutableStateOf("")
            }

            // Vérification de la session utilisateur
            LaunchedEffect(Unit) {

                auth.awaitInitialization()

                currentScreen =
                    if (auth.currentSessionOrNull() != null)
                        "home"
                    else
                        "signup"
            }

            RestoAppTheme {

                when (currentScreen) {

                    // ==============================
                    // CHARGEMENT DE LA SESSION
                    // ==============================

                    "loading" -> {

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(background),
                            contentAlignment = Alignment.Center
                        ) {

                            CircularProgressIndicator(
                                color = orange
                            )
                        }
                    }

                    // ==============================
                    // INSCRIPTION
                    // ==============================

                    "signup" -> {

                        SignUpScreen(

                            onSignUp = { name, email, password ->

                                scope.launch {

                                    try {

                                        auth.signUpWith(Email) {

                                            this.email = email
                                            this.password = password

                                            data = buildJsonObject {
                                                put("full_name", name)
                                            }
                                        }

                                        Toast.makeText(
                                            this@MainActivity,
                                            "Inscription réussie !",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        currentScreen =
                                            if (auth.currentSessionOrNull() != null)
                                                "home"
                                            else
                                                "login"

                                    } catch (e: CancellationException) {

                                        throw e

                                    } catch (e: Exception) {

                                        Toast.makeText(
                                            this@MainActivity,
                                            "Erreur : ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            },

                            onLoginClick = {

                                authError = ""
                                currentScreen = "login"
                            }
                        )
                    }

                    // ==============================
                    // CONNEXION
                    // ==============================

                    "login" -> {

                        LoginScreen(

                            onLogin = { email, password ->

                                isLoading = true
                                authError = ""

                                scope.launch {

                                    try {

                                        auth.signInWith(Email) {

                                            this.email = email
                                            this.password = password
                                        }

                                        currentScreen = "home"

                                        Toast.makeText(
                                            this@MainActivity,
                                            "Connexion réussie !",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                    } catch (e: CancellationException) {

                                        throw e

                                    } catch (e: Exception) {

                                        authError =
                                            "Connexion impossible. Vérifiez vos identifiants et votre connexion Internet."

                                    } finally {

                                        isLoading = false
                                    }
                                }
                            },

                            onSignUpClick = {

                                authError = ""
                                currentScreen = "signup"
                            },

                            isLoading = isLoading,
                            authError = authError
                        )
                    }

                    // ==============================
                    // PAGE D'ACCUEIL
                    // ==============================

                    "home" -> {

                        // Récupérer l'utilisateur connecté
                        val user = auth.currentUserOrNull()

                        Column(

                            modifier = Modifier
                                .fillMaxSize()
                                .background(background)
                                .padding(24.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally,

                            verticalArrangement =
                                Arrangement.Center

                        ) {

                            // Logo RestoApp
                            Box(

                                modifier = Modifier
                                    .size(85.dp)
                                    .background(
                                        orange,
                                        CircleShape
                                    ),

                                contentAlignment = Alignment.Center

                            ) {

                                Text(
                                    text = "R",
                                    fontSize = 45.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(20.dp)
                            )

                            // Titre de bienvenue
                            Text(
                                text = "Bienvenue sur RestoApp",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF292421)
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            // Email de l'utilisateur
                            Text(
                                text = user?.email ?: "",
                                color = Color.Gray
                            )

                            Spacer(
                                modifier = Modifier.height(30.dp)
                            )

                            // Carte de l'espace personnel
                            Card(

                                modifier = Modifier.fillMaxWidth(),

                                shape = RoundedCornerShape(25.dp),

                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),

                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 4.dp
                                )

                            ) {

                                Column(
                                    modifier = Modifier.padding(22.dp)
                                ) {

                                    Text(
                                        text = "Mon espace personnel",
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(
                                        modifier = Modifier.height(20.dp)
                                    )

                                    // ==============================
                                    // BOUTON MON PROFIL
                                    // ==============================

                                    Button(

                                        onClick = {
                                            currentScreen = "profile"
                                        },

                                        enabled = !isLoading,

                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(53.dp),

                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = orange
                                        ),

                                        shape = RoundedCornerShape(13.dp)

                                    ) {

                                        Text(
                                            text = "Mon profil",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(
                                        modifier = Modifier.height(15.dp)
                                    )

                                    // ==============================
                                    // BOUTON MES FAVORIS
                                    // ==============================

                                    OutlinedButton(

                                        onClick = {
                                            currentScreen = "favorites"
                                        },

                                        enabled = !isLoading,

                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(53.dp),

                                        shape = RoundedCornerShape(13.dp)

                                    ) {

                                        Text(
                                            text = "Mes favoris",
                                            color = orange,
                                            fontSize = 16.sp
                                        )
                                    }

                                    Spacer(
                                        modifier = Modifier.height(15.dp)
                                    )

                                    // ==============================
                                    // BOUTON RECHERCHER DES RESTAURANTS
                                    // ==============================

                                    Button(

                                        onClick = {
                                            currentScreen = "search"
                                        },

                                        enabled = !isLoading,

                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(53.dp),

                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = orange
                                        ),

                                        shape = RoundedCornerShape(13.dp)

                                    ) {

                                        Text(
                                            text = "Rechercher des restaurants",
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(
                                        modifier = Modifier.height(15.dp)
                                    )

                                    // ==============================
                                    // BOUTON DE DÉCONNEXION
                                    // ==============================

                                    OutlinedButton(

                                        enabled = !isLoading,

                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(53.dp),

                                        shape = RoundedCornerShape(13.dp),

                                        onClick = {

                                            isLoading = true

                                            scope.launch {

                                                try {

                                                    // Fermer la session
                                                    auth.signOut()

                                                    authError = ""
                                                    currentScreen = "login"

                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        "Déconnexion réussie",
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                } catch (e: CancellationException) {

                                                    throw e

                                                } catch (e: Exception) {

                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        "Erreur de déconnexion",
                                                        Toast.LENGTH_LONG
                                                    ).show()

                                                } finally {

                                                    isLoading = false
                                                }
                                            }
                                        }

                                    ) {

                                        Text(
                                            text = if (isLoading)
                                                "Déconnexion..."
                                            else
                                                "Se déconnecter",

                                            color = Color.Red
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ==============================
                    // PAGE MON PROFIL
                    // ==============================

                    "profile" -> {

                        ProfileScreen(

                            onBack = {
                                currentScreen = "home"
                            }
                        )
                    }

                    // ==============================
                    // PAGE MES FAVORIS
                    // ==============================

                    "favorites" -> {

                        FavoritesScreen(

                            onBack = {
                                currentScreen = "home"
                            }
                        )
                    }

                    // ==============================
                    // RECHERCHE DE RESTAURANTS
                    // ==============================

                    "search" -> {

                        RestaurantSearchScreen(

                            onBack = {
                                currentScreen = "home"
                            }
                        )
                    }
                }
            }
        }
    }
}
