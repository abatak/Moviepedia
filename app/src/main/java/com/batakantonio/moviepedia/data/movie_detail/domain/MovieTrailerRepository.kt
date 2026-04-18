package com.batakantonio.moviepedia.data.movie_detail.domain

import com.batakantonio.moviepedia.data.movie_detail.MovieTrailer
import com.batakantonio.moviepedia.utils.Response
import kotlinx.coroutines.flow.Flow

interface MovieTrailerRepository {
    fun fetchMovieTrailer(movieId: String, isTv: Boolean): Flow<Response<List<MovieTrailer>>>
}