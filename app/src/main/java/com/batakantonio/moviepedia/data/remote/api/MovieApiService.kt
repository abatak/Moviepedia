package com.batakantonio.moviepedia.data.remote.api

import com.batakantonio.moviepedia.data.models.MovieDTO
import com.batakantonio.moviepedia.utils.TMDB
import com.batakantonio.moviepedia.utils.TMDB.TRENDING_MOVIE_ENDPOINT
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.path
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class MovieApiService @Inject constructor(private val client: HttpClient) {
    suspend fun fetchUpcomingMovie(): MovieDTO {
        val now = LocalDate.now()
        val tomorrow = now.plusDays(1).format(DateTimeFormatter.ISO_DATE)
        val endOfYear = "2026-12-31"
        val currentYear = 2026 // Lock it to the actual current year

        return client.get {
            url {
                path("3/discover/movie")

                parameters.append("language", "en-US")
                parameters.append("region", "US")
                parameters.append("primary_release_year", currentYear.toString())
                // DATE RANGE: From tomorrow onwards
                parameters.append("primary_release_date.gte", tomorrow)
                // .lte = "Less Than or Equal to"
                parameters.append("primary_release_date.lte", endOfYear)
                // BLOCKBUSTER FILTERS - '3' (Theatrical, release in major cinemas)
                parameters.append("with_release_type", "3")
                parameters.append("sort_by", "popularity.desc")
            }
        }.body()
    }

    suspend fun fetchTrendingMovie(): MovieDTO {
        return client.get {
            url {
                path(TRENDING_MOVIE_ENDPOINT)
            }
        }.body()
    }

    suspend fun fetchTopRatedMovies(): MovieDTO {
        return client.get {
            url {
                path(TMDB.TOP_RATED_MOVIE_ENDPOINT)
            }
        }.body()
    }

    suspend fun fetchMoreLikeThisMovies(id: Int): MovieDTO {
        return client.get {
            url {
                path("3/movie/$id/similar")
            }
        }.body()
    }

    suspend fun fetchUpcomingTvSeries(): MovieDTO {

        // Dynamically gets next date
        val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)

        return client.get {
            url {
                path(TMDB.TV_UPCOMING_ENDPOINT)
                parameters.append("language", "en-US")
                parameters.append("first_air_date.gte", today) // .gte = greater or than equal
                parameters.append("sort_by", "popularity.desc") // .desc = descending
                parameters.append("with_original_language", "en")
            }
        }.body()
    }

    suspend fun fetchTrendingTvSeries(): MovieDTO {
        return client.get {
            url {
                path(TMDB.TRENDING_TV_ENDPOINT)
            }
        }.body()
    }

    suspend fun fetchTopRatedTvSeries(): MovieDTO {
        return client.get {
            url {
                path(TMDB.TOP_RATED_TV_ENDPOINT)
            }
        }.body()
    }

    suspend fun search(query: String): MovieDTO {
        return client.get {
            url {
                path(TMDB.SEARCH_MULTI)
                parameters.append("query", query)
            }
        }.body()
    }

    suspend fun fetchPersonMovies(personId: Int): MovieDTO {
        return client.get {
            url {
                path("3/person/$personId/combined_credits")
            }
        }.body()
    }
}