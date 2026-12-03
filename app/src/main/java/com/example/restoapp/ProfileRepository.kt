package com.example.restoapp

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from

object ProfileRepository {

    // Récupérer le profil de l'utilisateur connecté
    suspend fun getProfile(): Profile {

        val user = SupabaseClient.client.auth.currentUserOrNull()
            ?: error("Utilisateur non connecté")

        return SupabaseClient.client
            .from("profiles")
            .select {
                filter {
                    eq("id", user.id)
                }
            }
            .decodeSingle<Profile>()
    }

    // Récupérer l'adresse e-mail
    fun getEmail(): String {

        return SupabaseClient.client.auth
            .currentUserOrNull()?.email ?: ""
    }

    // Modifier le nom complet
    suspend fun updateProfile(fullName: String) {

        val user = SupabaseClient.client.auth.currentUserOrNull()
            ?: error("Utilisateur non connecté")

        SupabaseClient.client
            .from("profiles")
            .update({
                set("full_name", fullName)
            }) {
                filter {
                    eq("id", user.id)
                }
            }
    }
}