package com.batakantonio.moviepedia.data.movie_detail


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ActorDTO(
    @SerialName("id")
    val actorId: Int? = null,
    @SerialName("biography")
    val biography: String? = null,
    @SerialName("profile_path")
    val profilePath: String? = null
)