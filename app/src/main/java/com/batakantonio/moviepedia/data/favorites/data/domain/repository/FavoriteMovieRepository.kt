package com.batakantonio.moviepedia.data.favorites.data.domain.repository

import com.batakantonio.moviepedia.data.favorites.data.local.FavoriteMovies
import kotlinx.coroutines.flow.Flow

interface FavoriteMovieRepository {

    fun getFavorites() : Flow<List<FavoriteMovies>>

    fun getFavorite(movieId: Int) : Flow<FavoriteMovies?>

   suspend fun insertFavorite(favorite: FavoriteMovies)

    suspend fun deleteFavorite(favoriteMovies: FavoriteMovies)

    suspend fun deleteAllFavorites()

    suspend fun deleteFavoriteById(movieId: Int)

}