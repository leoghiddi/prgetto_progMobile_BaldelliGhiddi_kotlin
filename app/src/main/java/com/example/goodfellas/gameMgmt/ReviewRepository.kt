package com.example.goodfellas.gameMgmt

import android.util.Log
import com.example.goodfellas.models.Review
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class ReviewRepository {
    private val db = FirebaseFirestore.getInstance()
    private val reviewsCollection = db.collection("reviews")

    // Salva una nuova recensione su Firebase
    suspend fun addReview(review: Review): Result<String> {
        return try {
            val docRef = reviewsCollection.document()
            val reviewWithId = review.copy(id = docRef.id)
            docRef.set(reviewWithId.toMap()).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Recupera recensioni da Firebase filtrate per gameId
   /* suspend fun getReviewsFromFirebase(gameId: Int): Result<List<Review>> {
        return try {
            val querySnapshot = reviewsCollection
                .whereEqualTo("gameId", gameId)
                .get()
                .await()

            val reviews = querySnapshot.documents.mapNotNull { document ->
                // Mappa manualmente se non c'è un costruttore vuoto, oppure usa toObject
                // Se Review ha un costruttore che accetta tutti i campi, possiamo mapparlo dai dati
                val data = document.data
                if (data != null) {
                    Review(
                        id = document.id,
                        userId = data["userId"] as? String ?: "",
                        userGmt = data["userGmt"] as? String ?: "",
                        rating = (data["rating"] as? Number)?.toDouble() ?: 0.0,
                        date = data["date"] as? String ?: "",
                        text = data["text"] as? String ?: "",
                        gameId = gameId
                    )
                } else null
            }
            Result.success(reviews)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }*/
    fun getReviewsFromFirebase(gameId: Int, onUpdate: (List<Review>) -> Unit) {
        val collection = reviewsCollection

        collection
            .whereEqualTo("gameId", gameId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("ReviewRepository", "Errore listener: ${error.message}")
                    return@addSnapshotListener
                }

                val reviews = snapshot?.documents?.mapNotNull { document ->
                    try {
                        val data = document.data
                        if (data != null) {
                            Review(
                                id = document.id,
                                userId = data["userId"] as? String ?: "",
                                userGmt = data["userGmt"] as? String ?: "",
                                rating = (data["rating"] as? Number)?.toDouble() ?: 0.0,
                                date = data["date"] as? String ?: "",
                                text = data["text"] as? String ?: "",
                                gameId = (data["gameId"] as? Number)?.toInt() ?: gameId,

                            )
                        } else null
                    } catch (e: Exception) {
                        android.util.Log.e("ReviewRepository", "Errore mappatura: ${e.message}")
                        null
                    }
                } ?: emptyList()

                // Chiama il callback con la lista aggiornata
                onUpdate(reviews)
            }
    }
}
