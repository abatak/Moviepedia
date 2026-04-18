package com.batakantonio.moviepedia.data.domain

data class Movie(
    val backdropPath: String?,
    val genreIds: List<String>,
    val id: Int,
    val originalLanguage: String,
    val originalTitle: String,
    val overview: String,
    val popularity: Double,
    val posterPath: String?,
    val profilePath: String?,
    val releaseDate: String?,
    val title: String,
    val mediaType: String,
    val video: Boolean,
    val voteAverage: Double,
    val voteCount: Int
)
