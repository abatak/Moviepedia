package com.batakantonio.moviepedia.data.movie_detail.domain

import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.data.movie_detail.Actor
import com.batakantonio.moviepedia.data.movie_detail.domain.model.MovieDetail
import com.batakantonio.moviepedia.utils.Response
import kotlinx.coroutines.flow.Flow

interface MovieDetailRepository {
    fun fetchDetail(movieId: Int, isTv: Boolean): Flow<Response<MovieDetail>>

    fun fetchSimilarMovies(movieId: Int) : Flow<Response<List<Movie>>>
    fun fetchSimilarTvSeries(tvId: Int) : Flow<Response<List<Movie>>>

    fun fetchActorDetails(id: Int): Flow<Response<Actor>>
}