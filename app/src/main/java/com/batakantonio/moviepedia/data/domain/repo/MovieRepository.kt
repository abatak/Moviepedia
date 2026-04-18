package com.batakantonio.moviepedia.data.domain.repo

import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.utils.Response
import kotlinx.coroutines.flow.Flow

interface MovieRepository {

    fun fetchUpcomingMovie() : Flow<Response<List<Movie>>>
    fun fetchTrendingMovie() : Flow<Response<List<Movie>>>

    fun fetchTopRatedMovie() : Flow<Response<List<Movie>>>

    fun fetchUpcomingTvSeries() : Flow<Response<List<Movie>>>
    fun fetchTrendingTvSeries() : Flow<Response<List<Movie>>>
    fun fetchTopRatedTvSeries() : Flow<Response<List<Movie>>>

    fun search(query: String) : Flow<Response<List<Movie>>>

    fun fetchPersonMovies(personId: Int) :Flow<Response<List<Movie>>>

}