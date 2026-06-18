package com.example.goodfellas.gameMgmt

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.goodfellas.R
import com.example.goodfellas.models.Review

class ReviewAdapter : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    private var reviews = mutableListOf<Review>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_review, parent, false)
        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        holder.bind(reviews[position])
    }

    override fun getItemCount(): Int = reviews.size

    fun submitList(newReviews: List<Review>) {
        reviews.clear()
        reviews.addAll(newReviews)
        notifyDataSetChanged()
    }

    inner class ReviewViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val authorTextView: TextView = itemView.findViewById(R.id.textViewAutore)
        private val ratingTextView: TextView = itemView.findViewById(R.id.textViewRating)
        private val dateTextView: TextView = itemView.findViewById(R.id.textViewData)
        private val reviewTextView: TextView = itemView.findViewById(R.id.textViewRecensione)


        fun bind(review: Review) {
            authorTextView.text = review.userGmt
            ratingTextView.text = review.rating.toString()
            dateTextView.text = review.date
            reviewTextView.text = review.text


        }
    }
}

