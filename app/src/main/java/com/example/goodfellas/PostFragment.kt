package com.example.goodfellas

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.*

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

import android.util.Log
class PostFragment : Fragment(R.layout.fragment_post) {

    private lateinit var db: FirebaseFirestore
    private lateinit var postAdapter: PostAdapter
    private val postList = mutableListOf<Post>()
    private val gameNames = mutableListOf<String>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inizializzazione del firestore
        db = FirebaseFirestore.getInstance()

        // Riferimenti UI
        val fabCreate = view.findViewById<FloatingActionButton>(R.id.fabCreatePost)
        val searchView = view.findViewById<SearchView>(R.id.searchView)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewPosts)

        // Setup RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(context)
         postAdapter = PostAdapter(postList)
         recyclerView.adapter = postAdapter

        // Carica i nomi dei giochi per l'autocompletamento futuro
        caricaNomiGiochi()
    }
    private fun salvaPostSuFirebase(game: String, content: String) {
        val newPost = hashMapOf(
            "gameName" to game,
            "content" to content,
            "timestamp" to System.currentTimeMillis()
        )

        // Crea un nuovo documento nella collezione "Posts"
        db.collection("Posts")
            .add(newPost)
            .addOnSuccessListener {
                Toast.makeText(context, "Post pubblicato!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Errore", e)
            }
    }

    private fun cercarePost(nomeGioco: String) {
        db.collection("Posts")
            .whereEqualTo("gameName", nomeGioco)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                postList.clear()
                for (document in documents) {
                    val post = document.toObject(Post::class.java)
                    post.postId = document.id
                    postList.add(post)
                }
                postAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Errore durante la ricerca", e)
                Toast.makeText(context, "Errore nel caricamento", Toast.LENGTH_SHORT).show()
            }
    }

    private fun caricaNomiGiochi() {
        db.collection("Games")
            .get()
            .addOnSuccessListener { documents ->
                gameNames.clear()
                for (document in documents) {
                    // sost. a "title" il vero nome del campo nel db
                    val name = document.getString("title")
                    name?.let { gameNames.add(it) }
                }
            }
    }
}