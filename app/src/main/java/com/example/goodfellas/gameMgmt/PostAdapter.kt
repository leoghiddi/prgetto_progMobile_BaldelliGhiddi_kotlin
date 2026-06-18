package com.example.goodfellas.gameMgmt

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.goodfellas.models.Post
import com.example.goodfellas.R

class PostAdapter(private var posts: List<Post>) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val gameName: TextView = view.findViewById(R.id.txtGameName)

        val content: TextView = view.findViewById(R.id.txtPostContent)
        val sessionInfo: TextView = view.findViewById(R.id.txtSessionInfo) // Aggiunto per orario/tipo
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]

        holder.gameName.text = post.game
        holder.content.text = post.description


        holder.sessionInfo.text = "${post.sessionTime} | ${post.sessionType}"
    }

    override fun getItemCount() = posts.size

    fun updateData(newPosts: List<Post>) {
        this.posts = newPosts
        notifyDataSetChanged()
    }
}