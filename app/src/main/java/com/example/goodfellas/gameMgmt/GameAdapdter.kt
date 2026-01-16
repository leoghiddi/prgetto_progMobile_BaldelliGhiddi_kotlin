package com.example.goodfellas.gameMgmt

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.goodfellas.models.Game
import com.example.goodfellas.R



class GamesAdapter(
    private val games: MutableList<Game> = mutableListOf(),
    private val onItemClickListener: OnGameItemClickListener? = null
):RecyclerView.Adapter<GamesAdapter.GameViewHolder>() {

    interface OnGameItemClickListener {
        fun onPostDiRicercaClick(game: Game)
        fun onRecensioniClick(game: Game)
        fun onAddFavoritesClick(game: Game)

    }

    private val favoriteGames = mutableSetOf<Int>()
    override fun getItemCount(): Int = games.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GameViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_game, parent, false)
        return GameViewHolder(view)
    }

    override fun onBindViewHolder(holder: GameViewHolder, position: Int) {
        holder.bind(games[position])
    }


    fun updateFavorites(favoriteIds: Set<Int>) {
        favoriteGames.clear()
        favoriteGames.addAll(favoriteIds)
        notifyDataSetChanged()
    }
    fun updateGames(newGames: List<Game>) {
        games.clear()
        games.addAll(newGames)
        notifyDataSetChanged()
    }

    inner class GameViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageViewGame: ImageView = itemView.findViewById(R.id.imageViewGame)
        private val textViewGameName: TextView = itemView.findViewById(R.id.textViewGameName)
        private val textViewGenre: TextView = itemView.findViewById(R.id.textViewGenre)
        private val textViewRelease: TextView = itemView.findViewById(R.id.textViewPublisher)
        private val textViewRating: TextView = itemView.findViewById(R.id.textViewRating)
        private val goToPostTextView: TextView = itemView.findViewById(R.id.goToPostTewxtView)
        private val goToRecensioniTextView: TextView = itemView.findViewById(R.id.goToRecensioniTewxtView)
        private val addFavButton: ImageButton = itemView.findViewById(R.id.addFav_button)
        private val addFavTextView: TextView = itemView.findViewById(R.id.addFav_textView)
        private val imageButton: ImageButton = itemView.findViewById(R.id.addFav_button)




        fun bind(game: Game) {
            textViewGameName.text = game.name

            textViewRelease.text = game.released?.take(4)

            val generi = mutableListOf<String>()
            if (game.genres.isNotEmpty()) {
                val i = game.genres.size
                for (j in 0 until i) {
                    generi.add(game.genres[j].name)
                }
                textViewGenre.text = generi.joinToString()
            } else {
                textViewGenre.text = "N/A"
            }

            updateFavoriteStatus(game)

            // Rating
            textViewRating.text = String.format("%.1f", game.rating) + "/5"

            // Immagine di copertina
            game.backgroundImage.let { imageUrl ->
                Glide.with(itemView.context)
                    .load(imageUrl)
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.ic_error)
                    .into(imageViewGame)
            }

            // Click su "Post"
            goToPostTextView.setOnClickListener {
                onItemClickListener?.onPostDiRicercaClick(game)
            }

            // Click su "Recensioni"
            goToRecensioniTextView.setOnClickListener {
                onItemClickListener?.onRecensioniClick(game)
            }

            // Click su aggiungi preferiti
            addFavButton.setOnClickListener {
                onItemClickListener?.onAddFavoritesClick(game)

            }
            addFavTextView.setOnClickListener {
                onItemClickListener?.onAddFavoritesClick(game)

            }

            //Click sull'intera card
            /*itemView.setOnClickListener {
                // Se vuoi gestire il click sull'intero item
                // onItemClickListener?.onGameItemClick(game)
            }*/
        }
        fun updateFavoriteStatus(game: Game) {
            game.isFavorite = favoriteGames.contains(game.id)
            if (game.isFavorite) {
                imageButton.setImageResource(R.drawable.baseline_favorite_24)
                addFavTextView.text = "Rimuovi dai preferiti"
            } else {
                imageButton.setImageResource(R.drawable.outline_favorite_24)
                addFavTextView.text = "Aggiungi ai preferiti"
            }
        }

    }
}

