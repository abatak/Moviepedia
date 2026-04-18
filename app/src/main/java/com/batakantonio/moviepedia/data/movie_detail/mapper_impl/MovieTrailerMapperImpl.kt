package com.batakantonio.moviepedia.data.movie_detail.mapper_impl

import com.batakantonio.moviepedia.data.common.ApiMapper
import com.batakantonio.moviepedia.data.movie_detail.MovieTrailer
import com.batakantonio.moviepedia.data.movie_detail.MovieTrailerResult

class MovieTrailerMapperImpl : ApiMapper<List<MovieTrailer>, MovieTrailerResult> {

    // Maps the 'MovieTrailerResult' API response into a list of 'MovieTrailer' domain objects.
    override fun mapToDomain(apiDto: MovieTrailerResult): List<MovieTrailer> {
        val trailers = apiDto.results ?: emptyList()
        return trailers.map { dto ->
            MovieTrailer(
                id = formatEmptyString(dto.id, "id"),
                iso31661 = formatEmptyString(dto.iso31661, "iso31661"),
                iso6391 = formatEmptyString(dto.iso6391, "iso6391"),
                key = formatEmptyString(dto.key, default = ""),
                name = formatEmptyString(dto.name, "name"),
                official = dto.official ?: false,
                publishedAt = formatEmptyString(dto.publishedAt, "publishedAt"),
                site = formatEmptyString(dto.site, "site"),
                size = dto.size ?: 0,
                type = formatEmptyString(dto.type, "type")
            )
        }
    }

    fun formatEmptyString(value: String?, default: String): String {
        if (value.isNullOrEmpty()) return value ?: "Unknown $default"
        return value
    }
}