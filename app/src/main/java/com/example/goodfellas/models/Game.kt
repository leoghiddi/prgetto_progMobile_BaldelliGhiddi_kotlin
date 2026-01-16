package com.example.goodfellas.models

import com.google.gson.annotations.SerializedName

data class Game(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("name")
    val name: String = "",

    @SerializedName("background_image")
    val backgroundImage: String? = "",

    @SerializedName("rating")
    val rating: Double = 0.0,

    @SerializedName("released")
    val released: String? = "",

    @SerializedName("genres")
    val genres: List<Genre> = emptyList(),

    @SerializedName("description")
    val description: String = "",

    @SerializedName("metacritic")
    val metacritic: Int = 0,

    @SerializedName("isFavorite")
    var isFavorite: Boolean = false,


    )

data class GamesResponse(
    @SerializedName("results")
    val results: List<Game> = emptyList(),

    @SerializedName("count")
    val count: Int = 0,

    @SerializedName("next")
    val next: String? = null,

    @SerializedName("previous")
    val previous: String? = null
)


data class Genre(
    @SerializedName("id")
    val id: Long = 0,

    @SerializedName("name")
    val name: String = "",
)

