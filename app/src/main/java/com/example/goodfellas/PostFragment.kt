package com.example.goodfellas

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore

class PostFragment : Fragment(R.layout.fragment_post) {

    private lateinit var postAdapter: PostAdapter
    // Questa sarà la nostra "Sorgente della verità" (tutti i post del DB)
    private val allPosts = mutableListOf<Post>()

    // Riferimento a Firestore
    private val db = FirebaseFirestore.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val fab = view.findViewById<FloatingActionButton>(R.id.fabCreatePost)
        val searchView = view.findViewById<SearchView>(R.id.searchView)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewPosts)

        recyclerView.layoutManager = LinearLayoutManager(context)

        // Inizializziamo l'adapter
        postAdapter = PostAdapter(mutableListOf())
        recyclerView.adapter = postAdapter

        loadPostsFromFirestore()

        fab.setOnClickListener {
            findNavController().navigate(R.id.action_postFragment_to_createPostDialog)
        }

        setupSearchView(searchView)
    }

    private fun loadPostsFromFirestore() {
        db.collection("posts").addSnapshotListener { snapshots, e ->
            if (e != null) {
                Log.w("Firestore", "Listen failed.", e)
                return@addSnapshotListener
            }

            if (snapshots != null) {
                allPosts.clear() // Puliamo la lista locale
                for (doc in snapshots) {
                    val post = doc.toObject(Post::class.java)
                    allPosts.add(post)
                }
                // Mostriamo tutti i post appena scaricati
                postAdapter.updateData(allPosts)
            }
        }
    }

    private fun setupSearchView(searchView: SearchView) {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterPosts(newText)
                return true
            }
        })
    }

    private fun filterPosts(query: String?) {
        // Filtriamo partendo SEMPRE dalla lista completa (allPosts)
        val filteredList = if (query.isNullOrEmpty()) {
            allPosts
        } else {
            allPosts.filter {
                it.game?.contains(query, ignoreCase = true) == true ||
                        it.description?.contains(query, ignoreCase = true) == true ||
                        it.sessionType?.contains(query, ignoreCase = true) == true
            }
        }
        // Passiamo il risultato del filtro all'adapter
        postAdapter.updateData(filteredList)
    }
}