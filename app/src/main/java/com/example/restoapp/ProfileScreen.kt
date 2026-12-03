package com.example.restoapp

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
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    onBack: () -> Unit
) {
    val orange = Color(0xFFFF783E)
    val background = Color(0xFFFFF7F2)

    val scope = rememberCoroutineScope()

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var profileLoaded by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    // Charger le profil depuis Supabase
    LaunchedEffect(Unit) {
        try {
            val profile = ProfileRepository.getProfile()

            fullName = profile.fullName ?: ""
            email = ProfileRepository.getEmail()
            profileLoaded = true

        } catch (e: Exception) {
            message = "Impossible de charger le profil."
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

        Spacer(modifier = Modifier.height(40.dp))

        // Avatar utilisateur
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(orange, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = fullName.firstOrNull()
                    ?.uppercase() ?: "R",
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "Mon profil",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Gérez vos informations personnelles",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        if (isLoading) {

            CircularProgressIndicator(color = orange)

        } else {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(25.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {

                Column(
                    modifier = Modifier.padding(22.dp)
                ) {

                    Text(
                        "Informations personnelles",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Nom complet")

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = profileLoaded && !isSaving,
                        shape = RoundedCornerShape(13.dp)
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Text("Adresse e-mail")

                    OutlinedTextField(
                        value = email,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(13.dp)
                    )

                    Spacer(modifier = Modifier.height(25.dp))

                    // Enregistrer les modifications
                    Button(
                        onClick = {
                            if (fullName.isBlank()) {
                                message = "Veuillez saisir votre nom."
                            } else {
                                isSaving = true
                                scope.launch {
                                    try {
                                        ProfileRepository.updateProfile(
                                            fullName.trim()
                                        )

                                        fullName = ProfileRepository
                                            .getProfile().fullName ?: ""

                                        message = "Profil modifié avec succès !"

                                    } catch (e: Exception) {
                                        message = "Erreur de modification."
                                    } finally {
                                        isSaving = false
                                    }
                                }
                            }
                        },
                        enabled = profileLoaded && !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(53.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = orange
                        ),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Text(
                            if (isSaving) "Enregistrement..."
                            else "Enregistrer les modifications"
                        )
                    }

                    if (message.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(15.dp))
                        Text(message)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        TextButton(onClick = onBack) {
            Text("Retour à l'accueil", color = orange)
        }
    }
}

