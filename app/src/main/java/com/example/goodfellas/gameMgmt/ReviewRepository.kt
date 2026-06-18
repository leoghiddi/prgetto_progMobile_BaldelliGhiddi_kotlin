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


    fun getReviewsFromFirebase(gameId: Int, onUpdate: (List<Review>) -> Unit) {
        val collection = reviewsCollection

        collection
            .whereEqualTo("gameId", gameId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("ReviewRepository", "Errore listener: ${error.message}")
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
                        Log.e("ReviewRepository", "Errore mappatura: ${e.message}")
                        null
                    }
                } ?: emptyList()

                onUpdate(reviews)
            }
    }
}
