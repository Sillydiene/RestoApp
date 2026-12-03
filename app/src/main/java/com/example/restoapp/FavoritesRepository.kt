package com.example.restoapp

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object FavoritesRepository {

    // Récupérer l'identifiant de l'utilisateur connecté
    private fun getUserId(): String {
        return SupabaseClient.client.auth
            .currentUserOrNull()?.id
            ?: error("Utilisateur non connecté")
    }

    // Récupérer tous les favoris de l'utilisateur
    suspend fun getFavorites(): List<Favorite> {

        val userId = getUserId()

        return SupabaseClient.client
            .from("favorites")
            .select {
                filter {
                    eq("user_id", userId)
                }
            }
            .decodeList<Favorite>()
    }

    // Vérifier si le restaurant est déjà dans les favoris
    suspend fun isFavorite(placeId: String): Boolean {

        val userId = getUserId()

        val favorites = SupabaseClient.client
            .from("favorites")
            .select {
                filter {
                    eq("user_id", userId)
                    eq("place_id", placeId)
                }
            }
            .decodeList<Favorite>()

        return favorites.isNotEmpty()
    }

    // Ajouter un restaurant aux favoris
    suspend fun addFavorite(placeId: String) {

        val userId = getUserId()

        // Éviter les doublons
        if (!isFavorite(placeId)) {

            SupabaseClient.client
                .from("favorites")
                .insert(
                    buildJsonObject {
                        put("user_id", userId)
                        put("place_id", placeId)
                    }
                )
        }
    }

    // Supprimer un restaurant des favoris
    suspend fun removeFavorite(placeId: String) {

        val userId = getUserId()

        SupabaseClient.client
            .from("favorites")
            .delete {
                filter {
                    eq("user_id", userId)
                    eq("place_id", placeId)
                }
            }
    }
}