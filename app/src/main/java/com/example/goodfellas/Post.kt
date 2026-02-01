package com.example.goodfellas

data class Post(
    val gameName: String = "",
    val content: String = "",
    val timestamp: Long = 0L,
    var postId: String = ""
)