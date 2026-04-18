package com.batakantonio.moviepedia.data.movie_detail.mapper_impl

import com.batakantonio.moviepedia.data.common.ApiMapper
import com.batakantonio.moviepedia.data.movie_detail.CastDTO
import com.batakantonio.moviepedia.data.movie_detail.CreatedBy
import com.batakantonio.moviepedia.data.movie_detail.Crew
import com.batakantonio.moviepedia.data.movie_detail.MovieDetailDTO
import com.batakantonio.moviepedia.data.movie_detail.domain.model.Cast
import com.batakantonio.moviepedia.data.movie_detail.domain.model.MovieDetail
import com.batakantonio.moviepedia.data.movie_detail.domain.model.Review
import java.text.SimpleDateFormat
import java.util.Locale

class MovieDetailMapperImpl : ApiMapper<MovieDetail, MovieDetailDTO> {

    /**
     * Converts 'MovieDetailDTO' to 'MovieDetail' domain models, handling the mapping
     * of shared fields between Movies and TV Shows.
     */
    override fun mapToDomain(apiDto: MovieDetailDTO): MovieDetail {
        return MovieDetail(
            backdropPath = formatEmptyValue(apiDto.backdropPath),
            genreIds = apiDto.genres?.map { formatEmptyValue(it?.name) } ?: emptyList(),
            id = apiDto.id ?: 0,
            originalLanguage = formatEmptyValue(apiDto.originalLanguage, "language"),
            originalTitle = formatEmptyValue(apiDto.originalTitle, "title"),
            overview = formatEmptyValue(apiDto.overview, "overview"),
            popularity = apiDto.popularity ?: 0.0,
            posterPath = formatEmptyValue(apiDto.posterPath),
            releaseDate = formatEmptyValue(apiDto.releaseDate ?: apiDto.firstAirDate, "date"),
            title = formatEmptyValue(apiDto.title ?: apiDto.name, "title"),
            voteAverage = apiDto.voteAverage ?: 0.0,
            voteCount = apiDto.voteCount ?: 0,
            video = apiDto.video ?: false,
            directors = if (apiDto.createdBy?.isNotEmpty() == true) {
                formatCreatedBy(apiDto.createdBy)
            } else {
                formatCrew(apiDto.credits?.crew?.filter { it?.job == "Director" })
            },
            cast = formatCast(apiDto.credits?.cast),
            language = apiDto.spokenLanguages?.map { formatEmptyValue(it?.englishName) }
                ?: emptyList(),
            productionCountry = apiDto.productionCountries?.map { formatEmptyValue(it?.name) }
                ?: emptyList(),
            reviews = apiDto.reviews?.results?.map {
                Review(
                    author = formatEmptyValue(it?.author),
                    content = formatEmptyValue(it?.content),
                    createdAt = formatTimeStamp(time = it?.createdAt ?: "0"),
                    id = formatEmptyValue(it?.id),
                    rating = it?.actorDetails?.rating ?: 0.0
                )
            } ?: emptyList(),
            runTime = convertMinutesToHours(apiDto.runtime ?: apiDto.episodeRuntime?.firstOrNull() ?: 0 )
        )
    }

    private fun formatTimeStamp(pattern: String = "dd.MM.yy", time: String): String {
        val inputDateFormatter =
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())

        val outputDateFormatter = SimpleDateFormat(
            pattern,
            Locale.getDefault()
        )

        // Parse the input date string
        val date = inputDateFormatter.parse(time)

        // Format the parsed date to the described pattern
        val formattedDate = date?.let { outputDateFormatter.format(it) } ?: time

        return formattedDate
    }

    private fun convertMinutesToHours(minutes: Int): String {

        if (minutes < 0) return "Unknown duration"

        val hours = minutes / 60
        val remainingMinutes = minutes % 60

        return if (hours > 0) {
            "${hours}h:${remainingMinutes}m"
        } else {
            "${remainingMinutes}m" // Some TV series estimated less than one hour
        }
    }

    private fun formatEmptyValue(value: String?, default: String = ""): String {
        if (value.isNullOrEmpty()) return "Unknown $default"
        return value
    }

    private fun formatCast(catDto: List<CastDTO?>?, isDirector: Boolean = false): List<Cast> {
        return catDto?.map {
            val genderRole = if (it?.gender == 2) "Actor" else "Actress"
            Cast(
                id = it?.id ?: 0,
                name = formatEmptyValue(it?.name),
                genderRole = if (isDirector) "Director" else genderRole,
                character = if (isDirector) "Director" else formatEmptyValue(it?.character),
                profilePath = it?.profilePath
            )
        } ?: emptyList()
    }

    private fun formatCrew(crewDto: List<Crew?>? ): List<Cast> {
        return crewDto?.map {
            Cast(
                id = it?.id ?: 0,
                name = formatEmptyValue(it?.name),
                genderRole = "Director",
                character = "Director",
                profilePath = it?.profilePath
            )
        } ?: emptyList()
    }

    private fun formatCreatedBy(crewDTO: List<CreatedBy?>?) :List<Cast> {
        return crewDTO?.map {
            Cast(
                id = it?.id ?: 0,
                name = formatEmptyValue(it?.name),
                genderRole = "Director",
                character = "Director",
                profilePath = it?.profilePath
            )
        } ?: emptyList()
    }
}