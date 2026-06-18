package com.example.goodfellas.models

data class Post(
    var id: String? = null,
    val game: String? = null,
    val description: String? = null,
    val sessionTime: String? = null,
    val sessionType: String? = null,
    val userId: String? = null
) {
    // Il costruttore vuoto serve a Firestore per "riempire" l'oggetto
    constructor() : this("", "", "", "", "", "")
}