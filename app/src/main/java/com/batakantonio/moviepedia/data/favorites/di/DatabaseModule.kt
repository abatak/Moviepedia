package com.batakantonio.moviepedia.data.favorites.di

import android.content.Context
import androidx.room.Room
import com.batakantonio.moviepedia.data.favorites.data.local.FavoriteDao
import com.batakantonio.moviepedia.data.favorites.data.local.FavoritesDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Singleton
    @Provides
    fun provideDatabase(@ApplicationContext context: Context): FavoritesDatabase {
        return Room.databaseBuilder(
            context,
            FavoritesDatabase::class.java,
            "favorite_movies"

        ).build()
    }


    @Singleton
    @Provides
    fun provideDao(database: FavoritesDatabase) = database.dao
}