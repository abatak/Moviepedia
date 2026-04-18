package com.batakantonio.moviepedia.data.movie_detail


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieTrailerResult(
    @SerialName("id")
    val id: Int? = null,
    @SerialName("results")
    val results: List<MovieTrailerDTO>? = null
)