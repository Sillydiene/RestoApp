package com.example.restoapp


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LoginOrange = Color(0xFFFF783E)
private val LoginBackground = Color(0xFFFFF7F2)
private val LoginDark = Color(0xFF292421)

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit,
    onSignUpClick: () -> Unit,
    isLoading: Boolean = false,
    authError: String = ""
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LoginBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(15.dp))

        Box(
            modifier = Modifier
                .size(75.dp)
                .background(LoginOrange, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "R",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "RestoApp",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = LoginDark
        )

        Text(
            text = "Découvrez les meilleures tables près de vous",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(30.dp))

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
                    text = "Se connecter",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = LoginDark
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Bienvenue ! Connectez-vous à votre compte.",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    "Adresse e-mail",
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(7.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("exemple@email.com")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    shape = RoundedCornerShape(13.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    "Mot de passe",
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(7.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Votre mot de passe")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    visualTransformation =
                        if (passwordVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(
                            onClick = {
                                passwordVisible = !passwordVisible
                            }
                        ) {
                            Text(
                                if (passwordVisible) "Masquer"
                                else "Afficher",
                                color = LoginOrange
                            )
                        }
                    },
                    shape = RoundedCornerShape(13.dp),
                    singleLine = true
                )

                val message = errorMessage.ifEmpty { authError }

                if (message.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = {
                        errorMessage = when {
                            email.isBlank() || password.isBlank() ->
                                "Veuillez remplir tous les champs."

                            !email.contains("@") ->
                                "Adresse e-mail invalide."

                            else -> ""
                        }

                        if (errorMessage.isEmpty()) {
                            onLogin(email.trim(), password)
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(53.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LoginOrange
                    ),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text(
                        if (isLoading) "Connexion en cours..."
                        else "Se connecter",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Pas encore de compte ?",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    TextButton(
                        onClick = onSignUpClick,
                        enabled = !isLoading
                    ) {
                        Text(
                            "S'inscrire",
                            color = LoginOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
