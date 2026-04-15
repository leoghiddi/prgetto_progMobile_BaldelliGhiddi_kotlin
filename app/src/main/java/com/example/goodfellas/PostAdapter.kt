package com.example.goodfellas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Cambiamo 'val' in 'var' per poter aggiornare la lista quando cerchiamo o carichiamo da DB
class PostAdapter(private var posts: List<Post>) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val gameName: TextView = view.findViewById(R.id.txtGameName)
        // Assicurati che questi ID esistano nel tuo item_post.xml
        val content: TextView = view.findViewById(R.id.txtPostContent)
        val sessionInfo: TextView = view.findViewById(R.id.txtSessionInfo) // Aggiunto per orario/tipo
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]

        // Usiamo i nomi dei campi definiti nel tuo modello Post.kt
        holder.gameName.text = post.game
        holder.content.text = post.description

        // Mostriamo orario e tipologia insieme
        holder.sessionInfo.text = "${post.sessionTime} | ${post.sessionType}"
    }

    override fun getItemCount() = posts.size

    // Aggiungi questo per permettere al Fragment di aggiornare la lista
    fun updateData(newPosts: List<Post>) {
        this.posts = newPosts
        notifyDataSetChanged()
    }
}