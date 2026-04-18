package com.batakantonio.moviepedia.data.favorites.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorite_movies ORDER BY movieId ")
    fun getFavorites() : Flow<List<FavoriteMovies>>


    /**
     * Checks if a specific movie exists in the favorites table.
     * Returns a Flow that emits the movie if found, or null if it's not a favorite.
     */
    @Query("SELECT * FROM favorite_movies WHERE movieId == :movieId")
    fun getFavorite(movieId: Int) :Flow<FavoriteMovies?>


    /**
     * If the movie already exists (same ID), it replaces the old entry with the new one.
     * This runs on a background thread to prevent UI lag.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteMovies)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteMovies)

    @Query("DELETE FROM favorite_movies WHERE movieId = :movieId")
    suspend fun deleteFavoriteById(movieId: Int)

    @Query("DELETE FROM favorite_movies")
    suspend fun deleteAllFavorites()


}