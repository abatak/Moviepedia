package com.batakantonio.moviepedia.data.favorites.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters


@Database(entities = [FavoriteMovies::class], version = 10, exportSchema = false)
@TypeConverters(Converters::class)
abstract class FavoritesDatabase: RoomDatabase() {

    abstract val dao : FavoriteDao
}