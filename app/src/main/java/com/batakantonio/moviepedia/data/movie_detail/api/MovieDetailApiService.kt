package com.batakantonio.moviepedia.data.movie_detail.api

import com.batakantonio.moviepedia.data.models.MovieDTO
import com.batakantonio.moviepedia.data.movie_detail.ActorDTO
import com.batakantonio.moviepedia.data.movie_detail.MovieDetailDTO
import com.batakantonio.moviepedia.data.movie_detail.MovieTrailerResult
import com.batakantonio.moviepedia.utils.TMDB
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.path
import javax.inject.Inject


class MovieDetailApiService @Inject constructor(
    val client: HttpClient
) {

    suspend fun fetchDetail(id: Int, isTv: Boolean): MovieDetailDTO {

        val endpoint = if (isTv) TMDB.TV_DETAIL_ENDPOINT else TMDB.MOVIE_DETAIL_ENDPOINT

        return client.get {
            url {
                path(endpoint, id.toString())
                parameters.append("append_to_response", "credits,reviews")
            }
        }.body()
    }

    suspend fun fetchSimilarMovies(movieId: Int): MovieDTO {
        return client.get {
            url {
                path(TMDB.SIMILAR_MOVIE, movieId.toString(), "similar")
            }
        }.body()
    }

    suspend fun fetchSimilarTvSeries(tvId: Int): MovieDTO {
        return client.get {
            url {
                path(TMDB.SIMILAR_TV, tvId.toString(), "similar")
            }
        }.body()
    }


    suspend fun fetchActorDetails(actorId: Int): ActorDTO {
        return client.get {
            url {
                path(TMDB.PERSON_CREDIT_ENDPOINT, actorId.toString())
            }
        }.body()
    }

    suspend fun fetchMovieTrailer(movieId: String, isTv: Boolean): MovieTrailerResult {

        // Select the correct path
        val endpoint = if (isTv) "tv" else "movie"
        return client.get {
            url {
                path("3", endpoint, movieId, TMDB.VIDEO_ENDPOINT)
            }
        }.body()
    }
}