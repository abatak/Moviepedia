package com.batakantonio.moviepedia.data.movie_detail

import kotlinx.serialization.SerialName

data class MovieTrailer (
    val id: String,
    val iso31661: String,
    val iso6391: String,
    val key: String,
    val name: String,
    val official: Boolean,
    val publishedAt: String,
    val site: String,
    val size: Int,
    val type: String
)