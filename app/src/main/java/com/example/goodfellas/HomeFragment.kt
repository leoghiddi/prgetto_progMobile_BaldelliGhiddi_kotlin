package com.example.goodfellas

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.Button
import androidx.core.os.bundleOf
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.goodfellas.gameMgmt.FavoritesRepository
import com.example.goodfellas.gameMgmt.GamesAdapter
import com.example.goodfellas.models.Game
import kotlinx.coroutines.launch


class HomeFragment : Fragment(), GamesAdapter.OnGameItemClickListener {

    private lateinit var auth : FirebaseAuth
    private lateinit var firestore : FirebaseFirestore
    private lateinit var gamertag : String
    private lateinit var textViewMess: TextView
    private lateinit var textViewGt: TextView
    private lateinit var buttonAddGames: Button
    private lateinit var welcomeLayout: View
    private lateinit var favoritesLayout: View
    private lateinit var recyclerView: RecyclerView
    private lateinit var gamesAdapter: GamesAdapter
    private lateinit var favoritesRepository: FavoritesRepository
    private val favoriteGames = mutableSetOf<Int>()



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //inizializza le view
        textViewMess = view.findViewById(R.id.textViewMess)
        textViewGt = view.findViewById(R.id.textViewGamerTag)
        buttonAddGames = view.findViewById(R.id.button2)
        welcomeLayout = view.findViewById(R.id.layoutWelcome)
        favoritesLayout = view.findViewById(R.id.layoutFavorites)
        recyclerView = view.findViewById(R.id.recyclerViewFavorites)

        setupFirebase()

        getUserData()

        setupAdapter()

        loadFavorites()

        setupFavoritesListener()

        buttonAddGames.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_searchFragment)
        }

    }


    private fun setupAdapter() {
            favoritesRepository = FavoritesRepository()

            gamesAdapter = GamesAdapter(onItemClickListener = this)

            recyclerView.layoutManager = LinearLayoutManager(requireContext())
            recyclerView.adapter = gamesAdapter

    }
    private fun setupFavoritesListener() {
        favoritesRepository.getFavoritesLive { favorites ->
            favoriteGames.clear()
            favoriteGames.addAll(favorites.map { it.id })
            gamesAdapter.updateFavorites(favoriteGames)
        }
    }

    private fun loadFavorites() {
        favoritesRepository.getFavoritesLive { favorites ->
            if (favorites.isEmpty()) {
                showWelcomeMessage()
            } else {
                showFavoritesList(favorites)
            }
        }
    }

    private fun showWelcomeMessage() {
        // Mostra messaggio di benvenuto, nascondi lista
        welcomeLayout.visibility = View.VISIBLE
        favoritesLayout.visibility = View.GONE
        textViewMess.text = "Benvenuto "
    }
    private fun showFavoritesList(favorites: List<Game>) {
        // Mostra lista, nascondi messaggio di benvenuto
        welcomeLayout.visibility = View.GONE
        favoritesLayout.visibility = View.VISIBLE
        textViewMess.text = "Bentornato "


        // Aggiorna adapter
        gamesAdapter.updateGames(favorites)

    }
    private fun getUserData() {
        val currentUser = auth.currentUser
        firestore.collection("users").document(currentUser!!.uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    gamertag = document.getString("gamertag") ?: ""
                    textViewGt.text = "$gamertag"
                }
            }
            .addOnFailureListener { exception ->
                println("Errore: ${exception.message}")
            }
    }

    private fun setupFirebase() {
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

    }

    override fun onPostDiRicercaClick(game: Game) {
        findNavController().navigate(
            R.id.action_homeFragment_to_postFragment,
        )
    }

    override fun onRecensioniClick(game: Game) {
        val action = HomeFragmentDirections.actionHomeFragmentToReviewFragment(
                gameId = game.id,
                gameName = game.name,
            )
        findNavController().navigate(action)
    }

    override fun onAddFavoritesClick(game: Game) {
        lifecycleScope.launch {
            game.isFavorite = favoriteGames.contains(game.id)
            if (game.isFavorite) {
                // Rimuovi dai preferiti
                favoritesRepository.removeFromFavorites(game.id, game)
                favoriteGames.remove(game.id)
                gamesAdapter.updateFavorites(favoriteGames)
            } else {
                // Aggiungi ai preferiti
                favoritesRepository.addToFavorites(game)
                favoriteGames.add(game.id)
                gamesAdapter.updateFavorites(favoriteGames)

            }
        }
    }
}
