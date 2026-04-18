package com.batakantonio.moviepedia.data.movie_detail


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Credits(
    @SerialName("cast")
    val cast: List<CastDTO?>? = null,
    @SerialName("crew")
    val crew: List<Crew?>? = null
)