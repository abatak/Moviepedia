package com.batakantonio.moviepedia.data.favorites.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "favorite_movies")
data class FavoriteMovies(
    @PrimaryKey
    val movieId: Int,
    val title: String?,
    val favorite: Boolean = false,
    val backdropPath: String?,
    val genreIds: List<String>?,
    val originalLanguage: String?,
    val originalTitle: String?,
    val overview: String?,
    val popularity: Double?,
    val posterPath: String? = null,
    val profilePath: String?,
    val releaseDate: String?,
    val mediaType: String,
    val video: Boolean = false,
    val voteAverage: Double?,
    val voteCount: Int?
)





