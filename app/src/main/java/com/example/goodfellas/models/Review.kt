package com.example.goodfellas.models


import com.example.goodfellas.R
import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Review(
    @SerializedName("id")
    val id: String,

    @SerializedName("userGmt")
    val userGmt: String,

    @SerializedName("rating")
    val rating: Double,

    @SerializedName("date")
    val date: String,

    @SerializedName("text")
    val text: String,

    @SerializedName("gameId")
    val gameId: Int?,

    @SerializedName("userId")
    val userId: String

) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "userId" to userId,
            "userGmt" to userGmt,
            "rating" to rating,
            "date" to date,
            "text" to text,
            "gameId" to (gameId ?: 0),
        )
    }
}
