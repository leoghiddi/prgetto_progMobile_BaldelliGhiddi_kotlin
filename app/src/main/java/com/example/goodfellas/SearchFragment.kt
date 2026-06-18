package com.example.goodfellas

import android.widget.TextView
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SearchView
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.goodfellas.gameMgmt.FavoritesRepository
import com.example.goodfellas.gameMgmt.GameRepository
import com.example.goodfellas.gameMgmt.GamesAdapter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.goodfellas.models.Game


class SearchFragment : Fragment(), GamesAdapter.OnGameItemClickListener {

    private lateinit var searchView: SearchView
    private lateinit var recyclerView: RecyclerView

    private lateinit var errorTextView: TextView
    private var isShowingPopularGames = true
    private lateinit var gamesAdapter: GamesAdapter
    private var searchJob: Job? = null
    private val repository = GameRepository()
    private val favoriteGames = mutableSetOf<Int>()
    private val favoritesRepository = FavoritesRepository()



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inizializzazione delle view
        searchView = view.findViewById(R.id.searchView)
        recyclerView = view.findViewById(R.id.recyclerViewGames)
        errorTextView = view.findViewById(R.id.errorTextView)


        //Setup Adapter
        gamesAdapter = GamesAdapter(onItemClickListener = this)

        // Setup RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = gamesAdapter

        // Carica giochi popolari all'avvio
        loadPopularGames()

        // Setup SearchView
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { performSearch(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let { query ->
                    if (query.isNotEmpty()) {
                        isShowingPopularGames = false

                        if (query.length >= 2) {
                            searchJob?.cancel()
                            searchJob = lifecycleScope.launch {
                                delay(500)
                                performSearch(query.trim())
                            }
                        } else if (query.length == 1) {
                            // Se c'è solo un carattere, svuota i risultati
                            gamesAdapter.updateGames(emptyList())
                        }
                    } else {
                        // La query è vuota, mostra di nuovo i popolari
                        if (!isShowingPopularGames) {
                            isShowingPopularGames = true
                            loadPopularGames()
                        }
                    }
                }
                return true
            }
        })
    }

    override fun onPostDiRicercaClick(game: Game) {
        findNavController().navigate(
            R.id.action_searchFragment_to_postFragment,
        )
    }

    override fun onRecensioniClick(game: Game) {
        val action = SearchFragmentDirections.actionSearchFragmentToReviewFragment(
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

    private fun loadPopularGames() {
        lifecycleScope.launch {

            val result = repository.getPopularGames(pageSize = 50)

            result.fold(
                onSuccess = { games ->
                    if (games.isNotEmpty()) {

                        setupFavoritesListener()

                        gamesAdapter.updateGames(games)
                        recyclerView.visibility = View.VISIBLE
                    } else {
                        showError()
                    }
                },
                onFailure = { exception ->
                    showError()
                }
            )
        }
    }
    private fun performSearch(query: String) {
        repository.resetCounter()
        repository.clearCache()

        lifecycleScope.launch {
            val allGames = mutableListOf<Game>()
            var page = 1
            var hasMore = true


            while (hasMore && allGames.size < 100) {
                val result = repository.searchGames(query, page)

                result.fold(
                    onSuccess = { games ->
                        if (games.isNotEmpty()) {

                            allGames.addAll(games)
                            val sortedGames = sortAllGamesByRelevance(allGames, query)

                            setupFavoritesListener()

                            gamesAdapter.updateGames(sortedGames)
                            recyclerView.visibility = View.VISIBLE

                            page++

                            if (games.size < 20 || allGames.size >= 100) {
                                hasMore = false
                            }
                        } else {
                            hasMore = false
                        }
                    },
                    onFailure = { exception ->
                        hasMore = false
                        showError()
                    }
                )
            }

            if (allGames.isEmpty()) {
                showNoResults()
            }
        }
    }

    private fun sortAllGamesByRelevance(games: List<Game>, query: String): List<Game> {
        val queryLower = query.lowercase()
        val queryWords = queryLower.split(" ")

        return games.sortedWith(compareByDescending<Game> { game ->
            val gameName = game.name.lowercase()
            when {
                queryWords.all { word -> gameName.contains(word) } -> 3
                gameName.contains(queryLower) -> 2
                queryWords.any { word -> gameName.contains(word) } -> 1
                else -> 0
            }
        }.thenByDescending { it.rating })
    }

    private fun setupFavoritesListener() {
        favoritesRepository.getFavoritesLive { favorites ->
            favoriteGames.clear()
            favoriteGames.addAll(favorites.map { it.id })
            gamesAdapter.updateFavorites(favoriteGames)
        }
    }

    private fun showNoResults() {
        gamesAdapter.updateGames(emptyList())
        recyclerView.visibility = View.GONE
        errorTextView.visibility = View.VISIBLE
        errorTextView.text = "Nessun risultato trovato"
    }

    private fun showError() {
        recyclerView.visibility = View.GONE
        errorTextView.visibility = View.VISIBLE
        errorTextView.text = "Errore di connesione"
    }
}