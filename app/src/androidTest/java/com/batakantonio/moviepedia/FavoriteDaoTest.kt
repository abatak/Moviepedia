package com.batakantonio.moviepedia

import com.batakantonio.moviepedia.data.favorites.data.local.FavoriteDao
import com.batakantonio.moviepedia.data.favorites.data.local.FavoriteMovies
import com.batakantonio.moviepedia.data.favorites.data.local.FavoritesDatabase
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.MatcherAssert.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject


@HiltAndroidTest
class FavoriteDaoTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var database: FavoritesDatabase

    @Inject
    lateinit var dao: FavoriteDao


    @Before
    fun setup() {
        hiltRule.inject()
    }

    @After
    fun tearDown() {
        database.close()
    }


    @Test
    fun insertFavorite_returns_in_Flow() = runTest {
        val movie = FavoriteMovies(
            movieId = 1,
            title = "Greenland",
            favorite = true,
            backdropPath = "",
            genreIds = listOf("Action", "Drama"),
            originalLanguage = "en",
            originalTitle = "Greenland",
            overview = "",
            popularity = 7.5,
            posterPath = "",
            releaseDate = "01.01.2020.",
            mediaType = "movie",
            video = false,
            voteAverage = 6.9,
            voteCount = 1000,
            profilePath = ""
        )

        dao.insertFavorite(movie)

        val allFavorites = dao.getFavorites().first()

        assertThat(allFavorites.size, `is`(1))
        assertThat(allFavorites[0].title, `is`("Greenland"))

    }

    @Test
    fun deleteFavorite_removes_from_db() = runTest {
        val movie = FavoriteMovies(
            movieId = 1,
            title = "Greenland",
            favorite = true,
            backdropPath = "",
            genreIds = listOf("Action", "Drama"),
            originalLanguage = "en",
            originalTitle = "Greenland",
            overview = "",
            popularity = 7.5,
            posterPath = "",
            releaseDate = "01.01.2020.",
            mediaType = "movie",
            video = false,
            voteAverage = 6.9,
            voteCount = 1000,
            profilePath = ""
        )
        dao.insertFavorite(movie)

        // Delete the movie object
        dao.deleteFavorite(movie)

        val favorites = dao.getFavorites().first()
        assertThat(favorites.isEmpty(), `is`(true))
    }

    @Test
    fun deleteFavoriteById_removes_correct_movie() = runTest {
        val movie1 = FavoriteMovies(
            movieId = 1,
            title = "Greenland",
            favorite = true,
            backdropPath = "",
            genreIds = listOf("Action", "Drama"),
            originalLanguage = "en",
            originalTitle = "Greenland",
            overview = "",
            popularity = 7.5,
            posterPath = "",
            releaseDate = "01.01.2020.",
            mediaType = "movie",
            video = false,
            voteAverage = 6.9,
            voteCount = 1000,
            profilePath = ""
        )

        val movie2 = FavoriteMovies(
            movieId = 2,
            title = "Mercy",
            favorite = true,
            backdropPath = "",
            genreIds = listOf("Action", "Thriller"),
            originalLanguage = "en",
            originalTitle = "Mercy",
            overview = "",
            popularity = 6.7,
            posterPath = "",
            releaseDate = "20.01.2026.",
            mediaType = "movie",
            video = false,
            voteAverage = 6.7,
            voteCount = 1000,
            profilePath = ""
        )

        dao.insertFavorite(movie1)
        dao.insertFavorite(movie2)

        dao.deleteFavoriteById(2)

        val favorites = dao.getFavorites().first()
        assertThat(favorites.size, `is`(1))
        assertThat(favorites[0].movieId, `is`(1))
    }

    @Test
    fun deleteAllFavorites_from_db() = runTest {
        val movie1 = FavoriteMovies(
            movieId = 1,
            title = "Greenland",
            favorite = true,
            backdropPath = "",
            genreIds = listOf("Action", "Drama"),
            originalLanguage = "en",
            originalTitle = "Greenland",
            overview = "",
            popularity = 7.5,
            posterPath = "",
            releaseDate = "01.01.2020.",
            mediaType = "movie",
            video = false,
            voteAverage = 6.9,
            voteCount = 1000,
            profilePath = ""
        )

        val movie2 = FavoriteMovies(
            movieId = 2,
            title = "Mercy",
            favorite = true,
            backdropPath = "",
            genreIds = listOf("Action", "Thriller"),
            originalLanguage = "en",
            originalTitle = "Mercy",
            overview = "",
            popularity = 6.7,
            posterPath = "",
            releaseDate = "20.01.2026.",
            mediaType = "movie",
            video = false,
            voteAverage = 6.7,
            voteCount = 1000,
            profilePath = ""
        )

        dao.insertFavorite(movie1)
        dao.insertFavorite(movie2)

        dao.deleteAllFavorites()

        val favorites = dao.getFavorites().first()
        assertThat(favorites.isEmpty(), `is`(true))
    }
}