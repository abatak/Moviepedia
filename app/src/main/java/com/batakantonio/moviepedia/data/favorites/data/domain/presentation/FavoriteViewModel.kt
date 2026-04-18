package com.batakantonio.moviepedia.data.favorites.data.domain.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.data.favorites.data.domain.repository.FavoriteMoviesRepositoryImpl
import com.batakantonio.moviepedia.data.favorites.data.local.FavoriteMapper.toFavoriteEntity
import com.batakantonio.moviepedia.data.favorites.data.local.FavoriteMovies
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class FavoriteViewModel @Inject constructor(
    val favoriteRepository: FavoriteMoviesRepositoryImpl
) : ViewModel() {


    // Favorites State from DB
    val favoriteMovies = favoriteRepository.getFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // A helper set for Home Screen
    val favoriteIds: StateFlow<Set<Int>> = favoriteRepository.getFavorites()
        .map { list ->
            list.map { it.movieId }.toSet()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet()
        )

    fun toggleFavorite(movie: Movie, isTv: Boolean) {
        viewModelScope.launch {
            // The current list from the database to decide
            val allFavorites = favoriteRepository.getFavorites().first()
            val existingFavorite = allFavorites.find { it.movieId == movie.id }

            if (existingFavorite != null) {
                favoriteRepository.deleteFavoriteById(movie.id)
            } else {
                val entity = movie.toFavoriteEntity().copy(
                    mediaType = if (isTv) "tv" else "movie"
                )
                favoriteRepository.insertFavorite(entity)
            }
        }
    }

    fun deleteOneFavorite(favorite: FavoriteMovies) {
        viewModelScope.launch {
            favoriteRepository.deleteFavorite(favorite)
        }
    }

    fun deleteAllFavorites() {
        viewModelScope.launch {
            favoriteRepository.deleteAllFavorites()
        }
    }
}