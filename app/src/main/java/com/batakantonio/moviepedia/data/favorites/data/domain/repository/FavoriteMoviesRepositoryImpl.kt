package com.batakantonio.moviepedia.data.favorites.data.domain.repository

import com.batakantonio.moviepedia.data.favorites.data.local.FavoriteMovies
import com.batakantonio.moviepedia.data.favorites.data.local.FavoritesDatabase
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FavoriteMoviesRepositoryImpl @Inject constructor(
    val database: FavoritesDatabase
) : FavoriteMovieRepository {
    override fun getFavorites(): Flow<List<FavoriteMovies>> {
        return database.dao.getFavorites()
    }

    override fun getFavorite(movieId: Int): Flow<FavoriteMovies?> {
        return database.dao.getFavorite(movieId)
    }

    override suspend fun insertFavorite(favorite: FavoriteMovies) {
        return database.dao.insertFavorite(favorite)
    }

    override suspend fun deleteFavorite(favoriteMovies: FavoriteMovies) {
        return database.dao.deleteFavorite(favoriteMovies)
    }

    override suspend fun deleteAllFavorites() {
        return database.dao.deleteAllFavorites()
    }

    override suspend fun deleteFavoriteById(movieId: Int) {
        return database.dao.deleteFavoriteById(movieId)
    }
}

