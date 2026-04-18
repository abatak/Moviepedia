package com.batakantonio.moviepedia.data.domain.repo_impl

import com.batakantonio.moviepedia.data.common.ApiMapper
import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.data.domain.repo.MovieRepository
import com.batakantonio.moviepedia.data.models.MovieDTO
import com.batakantonio.moviepedia.data.remote.api.MovieApiService
import com.batakantonio.moviepedia.utils.Response
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class MovieRepositoryImpl(
    val movieApiService: MovieApiService,
    val apiMapper: ApiMapper<List<Movie>, MovieDTO>
) : MovieRepository {
    override fun fetchUpcomingMovie(): Flow<Response<List<Movie>>> = flow {
        emit(Response.Loading())
        val movieDto = movieApiService.fetchUpcomingMovie()
        apiMapper.mapToDomain(apiDto = movieDto).apply {
            emit(Response.Success(data = this))
        }

    }.catch { e ->
        emit(Response.Error(error = e))
    }.flowOn(Dispatchers.IO)

    override fun fetchTrendingMovie(): Flow<Response<List<Movie>>> = flow {
        emit(Response.Loading())
        val movieDto = movieApiService.fetchTrendingMovie()
        apiMapper.mapToDomain(movieDto).apply {
            emit(Response.Success(data = this))
        }
    }.catch { e ->
        emit(Response.Error(error = e))
    }.flowOn(Dispatchers.IO)

    override fun fetchTopRatedMovie(): Flow<Response<List<Movie>>> = flow {
        emit(Response.Loading())
        val movieDto = movieApiService.fetchTopRatedMovies()
        apiMapper.mapToDomain(movieDto).apply {
            emit(Response.Success(this))
        }
    }.catch { e ->
        emit(Response.Error(error = e))
    }.flowOn(Dispatchers.IO)


    override fun fetchUpcomingTvSeries(): Flow<Response<List<Movie>>> = flow {
        emit(Response.Loading())
        val tvDto = movieApiService.fetchUpcomingTvSeries()
        apiMapper.mapToDomain(tvDto).apply {
            emit(Response.Success(this))
        }
    }.catch { e ->
        emit(Response.Error(error = e))
    }.flowOn(Dispatchers.IO)

    override fun fetchTrendingTvSeries(): Flow<Response<List<Movie>>> = flow {
        emit(Response.Loading())
        val tvDto = movieApiService.fetchTrendingTvSeries()
        apiMapper.mapToDomain(tvDto).apply {
            emit(Response.Success(this))
        }
    }.catch { e ->
        emit(Response.Error(error = e))
    }.flowOn(Dispatchers.IO)

    override fun fetchTopRatedTvSeries(): Flow<Response<List<Movie>>> = flow {
        emit(Response.Loading())
        val tvDto = movieApiService.fetchTopRatedTvSeries()
        apiMapper.mapToDomain(tvDto).apply {
            emit(Response.Success(this))
        }
    }.catch { e ->
        emit(Response.Error(error = e))
    }.flowOn(Dispatchers.IO)


    override fun search(query: String): Flow<Response<List<Movie>>> = flow {
        emit(Response.Loading())

        val response = movieApiService.search(query)
        apiMapper.mapToDomain(response).apply {
            emit(Response.Success(data = this))
        }
    }.catch { e ->
        emit(Response.Error(error = e))
    }.flowOn(Dispatchers.IO)

    override fun fetchPersonMovies(personId: Int): Flow<Response<List<Movie>>> = flow {
        emit(Response.Loading())

        val response = movieApiService.fetchPersonMovies(personId)
        apiMapper.mapToDomain(response).apply {
            emit(Response.Success(this))
        }
    }.catch { e ->
        emit(Response.Error(error = e))
    }.flowOn(Dispatchers.IO)
}


