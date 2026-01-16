package com.example.goodfellas.gameMgmt

import com.example.goodfellas.models.Game
import com.example.goodfellas.rawgApi.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GameRepository {
    private val apiService = ApiClient.rawgApiService
    private val apiKey = ApiClient.getApiKey()
    private var totalLoaded = 0
    private val publisherCache = mutableMapOf<Int, String>()


    suspend fun searchGames(query: String, currentPage: Int = 1,):
            Result<List<Game>> {
        return withContext(Dispatchers.IO) {
            try {
                if (totalLoaded >= 10) {
                    return@withContext Result.success(emptyList())
                }
                val response = apiService.searchGames(
                    apiKey = apiKey,
                    query = query,
                    page = currentPage,
                    pageSize = 100,

                )
                if (response.isSuccessful) {
                    var games = response.body()?.results ?: emptyList()
                    val remainingSlots = 100 - totalLoaded
                    if (games.size > remainingSlots) {
                        games = games.take(remainingSlots)
                    }
                    val queryWords = query.lowercase().split(" ")

                    games = games.sortedWith(compareByDescending<Game> { game ->
                        val gameName = game.name.lowercase()
                        // Punteggio di rilevanza
                        when {
                            queryWords.all { word -> gameName.contains(word) } -> 3
                            gameName.contains(query.lowercase()) -> 2
                            queryWords.any { word -> gameName.contains(word) } -> 1
                            else -> 0
                        }
                    }.thenByDescending { it.metacritic }
                        .thenByDescending { it.rating }
                            .thenByDescending { it.released })

                    totalLoaded += games.size

                    Result.success(games)
                } else {
                    Result.failure(Exception("Errore: ${response.code()} - ${response.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    suspend fun getPopularGames(page: Int = 1, pageSize: Int = 50): Result<List<Game>> {
        return withContext(Dispatchers.IO) {
            try {
                // Chiamata API per giochi popolari (senza query di ricerca)
                val response = apiService.getPopularGames(
                    apiKey = apiKey,
                    page = page,
                    pageSize = pageSize,
                    ordering = "-metacritic, -rating" // Più popolari prima
                )

                if (response.isSuccessful) {
                    val games = response.body()?.results ?: emptyList()
                    Result.success(games)
                } else {
                    Result.failure(Exception("Errore API giochi popolari"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }


    fun resetCounter() {
        totalLoaded = 0
    }

    fun clearCache() {
        publisherCache.clear()
    }
}