package com.example.cineapp.model

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String,
    val rating: Float,
    val releaseYear: String
)
