package com.batakantonio.moviepedia.data.mapper_impl

import com.batakantonio.moviepedia.data.common.ApiMapper
import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.data.models.MovieDTO
import com.batakantonio.moviepedia.utils.GenreConstants

class MovieApiMapperImpl : ApiMapper<List<Movie>, MovieDTO> {

    fun formatEmptyValue(value: String?, default: String = ""): String {
        if (value.isNullOrEmpty()) return "Unknown $default"
        return value
    }

    fun formatGenre(genreIds: List<Int?>?): List<String> {
        return genreIds?.map {
            GenreConstants.getGenreNameById(it ?: 0)
        } ?: emptyList()
    }

    /**
     * Converts 'MovieDTO' to 'Movie' domain models, handling the mapping
     * of shared fields between Movies and TV Shows.
     */
    override fun mapToDomain(apiDto: MovieDTO): List<Movie> {

        val resultsList =
            apiDto.results ?: emptyList<com.batakantonio.moviepedia.data.models.Result>()
        val castList = apiDto.cast ?: emptyList<com.batakantonio.moviepedia.data.models.Result>()
        val crewList = apiDto.crew ?: emptyList<com.batakantonio.moviepedia.data.models.Result>()


        val combined = resultsList + castList + crewList

        // Filter out any nulls and map to Movie domain model
        return combined.filterNotNull().map { result ->
            Movie(
                id = result.id ?: 0,
                title = result.title ?: result.name ?: "Unknown",
                mediaType = result.mediaType ?: "movie",
                posterPath = result.posterPath ?: "",
                profilePath = result.profilePath ?: "",
                backdropPath = result.backdropPath ?: "",
                releaseDate = result.releaseDate ?: result.first_air_date ?: "",
                genreIds = formatGenre(result.genreIds),
                overview = result.overview ?: "",
                popularity = result.popularity ?: 0.0,
                voteAverage = result.voteAverage ?: 0.0,
                voteCount = result.voteCount ?: 0,
                video = result.video ?: false,
                originalLanguage = result.originalLanguage ?: "",
                originalTitle = result.originalTitle ?: ""
            )
        }.distinctBy { it.id } // Removes duplicates
    }
}







