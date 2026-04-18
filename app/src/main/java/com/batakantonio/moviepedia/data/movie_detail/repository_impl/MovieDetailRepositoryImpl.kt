package com.batakantonio.moviepedia.data.movie_detail.repository_impl

import com.batakantonio.moviepedia.data.common.ApiMapper
import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.data.models.MovieDTO
import com.batakantonio.moviepedia.data.movie_detail.Actor
import com.batakantonio.moviepedia.data.movie_detail.ActorDTO
import com.batakantonio.moviepedia.data.movie_detail.MovieDetailDTO
import com.batakantonio.moviepedia.data.movie_detail.api.MovieDetailApiService
import com.batakantonio.moviepedia.data.movie_detail.domain.MovieDetailRepository
import com.batakantonio.moviepedia.data.movie_detail.domain.model.MovieDetail
import com.batakantonio.moviepedia.utils.Response
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class MovieDetailRepositoryImpl(
    val movieDetailApiService: MovieDetailApiService,
    val movieDetailMapper: ApiMapper<MovieDetail, MovieDetailDTO>,
    val movieMapper: ApiMapper<List<Movie>, MovieDTO>,
    val actorMovieMapper: ApiMapper<Actor, ActorDTO>
) : MovieDetailRepository {
    override fun fetchDetail(movieId: Int, isTv: Boolean ): Flow<Response<MovieDetail>> = flow {
        emit(Response.Loading())
        val movieDetailDto = movieDetailApiService.fetchDetail(movieId, isTv)
        movieDetailMapper.mapToDomain(apiDto = movieDetailDto).apply {
            emit(Response.Success(data = this))
        }
    }.catch { e ->
        emit(Response.Error(error = e))
    }.flowOn(Dispatchers.IO)

    override fun fetchSimilarMovies(movieId: Int): Flow<Response<List<Movie>>> = flow {
        emit(Response.Loading())

        val movieDTO = movieDetailApiService.fetchSimilarMovies(movieId)
        movieMapper.mapToDomain(movieDTO).apply {
            emit(Response.Success(data = this))
        }
    }.catch { e ->
        emit(Response.Error(error = e))
    }.flowOn(Dispatchers.IO)

    override fun fetchSimilarTvSeries(tvId: Int): Flow<Response<List<Movie>>> = flow  {
        emit(Response.Loading())
        val tvDto = movieDetailApiService.fetchSimilarTvSeries(tvId)
        movieMapper.mapToDomain(tvDto).apply {
            emit(Response.Success(this))
        }
    }.catch {e ->
        emit(Response.Error(error = e))

    }.flowOn(Dispatchers.IO)

    override fun fetchActorDetails(id: Int): Flow<Response<Actor>> = flow {
        emit(Response.Loading())
        val actorMovieDTO = movieDetailApiService.fetchActorDetails(id)
        actorMovieMapper.mapToDomain(apiDto = actorMovieDTO).apply {
            emit(Response.Success(data = this))
        }
    }.catch { e->
        emit(Response.Error(error = e))
    }.flowOn(Dispatchers.IO)
}