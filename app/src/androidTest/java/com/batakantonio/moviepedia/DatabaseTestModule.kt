package com.batakantonio.moviepedia

import android.content.Context
import androidx.room.Room
import com.batakantonio.moviepedia.data.favorites.data.local.FavoritesDatabase
import com.batakantonio.moviepedia.data.favorites.di.DatabaseModule
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [DatabaseModule::class]
)
object DatabaseTestModule {

    @Singleton
    @Provides
    fun provideInMemoryDatabase(
        @ApplicationContext context: Context
    ) : FavoritesDatabase {
        return Room.inMemoryDatabaseBuilder(
            context,
            FavoritesDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @Singleton
    @Provides
    fun provideDao(database: FavoritesDatabase) = database.dao
}