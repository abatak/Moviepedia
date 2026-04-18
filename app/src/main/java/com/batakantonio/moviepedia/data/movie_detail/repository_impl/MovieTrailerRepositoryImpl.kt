package com.batakantonio.moviepedia.data.movie_detail.repository_impl

import com.batakantonio.moviepedia.data.common.ApiMapper
import com.batakantonio.moviepedia.data.movie_detail.MovieTrailer
import com.batakantonio.moviepedia.data.movie_detail.MovieTrailerResult
import com.batakantonio.moviepedia.data.movie_detail.api.MovieDetailApiService
import com.batakantonio.moviepedia.data.movie_detail.domain.MovieTrailerRepository
import com.batakantonio.moviepedia.utils.Response
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class MovieTrailerRepositoryImpl(
    val movieDetailApiService: MovieDetailApiService,
   val movieTrailerMapper: ApiMapper<List<MovieTrailer>, MovieTrailerResult>
) : MovieTrailerRepository {
    override fun fetchMovieTrailer(movieId: String, isTv: Boolean): Flow<Response<List<MovieTrailer>>> = flow {
        emit(Response.Loading())
        val movieTrailerDto = movieDetailApiService.fetchMovieTrailer(movieId, isTv)
        movieTrailerMapper.mapToDomain(apiDto = movieTrailerDto).apply {
            emit(Response.Success(data = this))

        }
    }.catch { e ->
        emit(Response.Error(error = e))
    }.flowOn(Dispatchers.IO )

}