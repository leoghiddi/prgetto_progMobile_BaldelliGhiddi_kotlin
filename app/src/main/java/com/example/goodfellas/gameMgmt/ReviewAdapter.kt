package com.example.goodfellas.gameMgmt


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.goodfellas.models.Review
import android.widget.TextView
import com.example.goodfellas.R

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
        private val authorTextView = itemView.findViewById<TextView>(R.id.textViewAutore)
        private val ratingTextView = itemView.findViewById<TextView>(R.id.textViewRating)
        private val dateTextView = itemView.findViewById<TextView>(R.id.textViewData)
        private val reviewTextView = itemView.findViewById<TextView>(R.id.textViewRecensione)

        fun bind(review: Review) {
            authorTextView.text = review.author
            ratingTextView.text = review.rating.toString()
            dateTextView.text = review.getFormattedDate()
            reviewTextView.text = review.text

        }
    }
}