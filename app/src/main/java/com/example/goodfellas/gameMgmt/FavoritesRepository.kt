package com.example.goodfellas.gameMgmt


import android.view.LayoutInflater
import android.view.ViewGroup
import com.example.goodfellas.R
import com.example.goodfellas.gameMgmt.GamesAdapter.GameViewHolder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.goodfellas.models.Game
import com.example.goodfellas.models.Genre
import kotlinx.coroutines.tasks.await



class FavoritesRepository    {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()


    private fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    private fun getFavoritesCollection() = getCurrentUserId()?.let { userId ->
        db.collection("users").document(userId).collection("favorites")
    }

    suspend fun addToFavorites(game: Game): Boolean {
        return try {
            val favoritesCollection = getFavoritesCollection() ?: return false

            val gameMap = hashMapOf(
                "id" to game.id,
                "name" to game.name,
                "backgroundImage" to game.backgroundImage,
                "rating" to game.rating,
                "released" to game.released,
                "genres" to game.genres.map { hashMapOf("id" to it.id, "name" to it.name) },
                "isFavorite" to game.isFavorite,
                "addedAt" to System.currentTimeMillis()
            )
            favoritesCollection.document(game.id.toString()).set(gameMap).await()
            game.isFavorite = true
            true
        } catch (e: Exception) {
            false
        }

    }

    suspend fun removeFromFavorites(gameId: Int,  game: Game): Boolean {
        return try {
            val favoritesCollection = getFavoritesCollection() ?: return false
            favoritesCollection.document(gameId.toString()).delete().await()
            game.isFavorite = false
            true
        } catch (e: Exception) {
            false
        }
    }

    // Controlla se è nei preferiti
    /*suspend fun isFavorite(gameId: Int): Boolean {
        return try {
            val favoritesCollection = getFavoritesCollection() ?: return false
            val document = favoritesCollection.document(gameId.toString()).get().await()
            document.exists()
        } catch (e: Exception) {
            false
        }
    }*/

    // Ottieni favoriti in tempo reale
    fun getFavoritesLive(onUpdate: (List<Game>) -> Unit) {
        val favoritesCollection = getFavoritesCollection() ?: return
        favoritesCollection
        .orderBy("addedAt", com.google.firebase.firestore.Query.Direction.ASCENDING)
        .addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            val favorites = snapshot?.documents?.mapNotNull { document ->
                try {
                    Game(
                        id = document.getLong("id")?.toInt() ?: 0,
                        name = document.getString("name") ?: "",
                        backgroundImage = document.getString("backgroundImage"),
                        rating = document.getDouble("rating") ?: 0.0,
                        released = document.getString("released"),
                        genres = (document.get("genres") as? List<Map<String, Any>>)?.map {
                            Genre(it["id"] as? Long ?: 0, it["name"] as? String ?: "")
                        } ?: emptyList()
                    )
                } catch (e: Exception) {
                    null
                }
            } ?: emptyList()

            onUpdate(favorites)
        }
    }
}