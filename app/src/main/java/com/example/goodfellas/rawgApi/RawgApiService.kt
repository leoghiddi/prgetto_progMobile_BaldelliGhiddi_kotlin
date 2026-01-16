package com.example.goodfellas.rawgApi

import com.example.goodfellas.models.GamesResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


interface RawgApiService {
    @GET("games")
    suspend fun searchGames(
        @Query("key") apiKey: String,
        @Query("search") query: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
    ): Response<GamesResponse>

    @GET("games")
    suspend fun getPopularGames(
        @Query("key") apiKey: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 50,
        @Query("ordering") ordering: String = "-metacritic, -rating"
    ): Response<GamesResponse>

}


