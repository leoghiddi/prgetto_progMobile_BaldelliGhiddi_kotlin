package com.example.goodfellas.models

import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Review(
    @SerializedName("author")
    val author: String,

    @SerializedName("rating")
    val rating: Int,

    @SerializedName("date")
    val date: String,

    @SerializedName("text")
    val text: String,

) {

    fun getFormattedDate(): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val dateObj = inputFormat.parse(date)
            outputFormat.format(dateObj ?: Date())
        } catch (e: Exception) {
            date
        }
    }

}
