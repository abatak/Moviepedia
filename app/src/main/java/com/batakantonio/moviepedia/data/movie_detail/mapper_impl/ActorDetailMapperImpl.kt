package com.batakantonio.moviepedia.data.movie_detail.mapper_impl

import com.batakantonio.moviepedia.data.common.ApiMapper
import com.batakantonio.moviepedia.data.movie_detail.Actor
import com.batakantonio.moviepedia.data.movie_detail.ActorDTO

class ActorDetailMapperImpl: ApiMapper<Actor, ActorDTO> {

    /**
     * Converts 'ActorDTO' to 'Actor' domain models, handling the mapping
     * of fields
     */
    override fun mapToDomain(apiDto: ActorDTO): Actor {
        return Actor(
            biography = formatEmptyValue(apiDto.biography, "biography"),
            profilePath = formatEmptyValue(apiDto.profilePath)
        )
    }

    private fun formatEmptyValue(value: String?, default: String = ""): String {
        if (value.isNullOrEmpty()) return "Unknown $default"
        return value
    }
}