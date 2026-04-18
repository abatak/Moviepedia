package com.batakantonio.moviepedia.data.favorites.data.local

import com.batakantonio.moviepedia.data.domain.Movie


/**
 * Mapper to convert between the Domain 'Movie' and the Database 'FavoriteMovies'.
 * This keeps our database structure separated from our UI structure.
 */
object FavoriteMapper {


    // Converts a Movie object into a Database Entity to be saved in Room.
    fun Movie.toFavoriteEntity(): FavoriteMovies {
        return FavoriteMovies(
            favorite = true,
            movieId = this.id,
            title = this.title,
            posterPath = this.posterPath,
            profilePath = this.profilePath,
            voteAverage = this.voteAverage,
            backdropPath = this.backdropPath,
            genreIds = this.genreIds,
            originalLanguage = this.originalLanguage,
            originalTitle = this.originalTitle,
            overview = this.overview,
            popularity = this.popularity,
            releaseDate = this.releaseDate,
            video = this.video,
            mediaType = this.mediaType,
            voteCount = this.voteCount
        )
    }
}


/**
 * Converts a Database Entity back into a Movie object for the UI.
 * Includes null safety to prevent null crashes.
 */
fun FavoriteMovies.toMovie(): Movie {
    return Movie(
        id = this.movieId,
        title = this.title ?: "Unknown Title",
        posterPath = this.posterPath ?: "",
        profilePath = this.profilePath ?: "",
        voteAverage = this.voteAverage ?: 0.0,
        backdropPath = this.backdropPath ?: "",
        genreIds = this.genreIds ?: emptyList(),
        originalLanguage = this.originalLanguage ?: "en",
        originalTitle = this.originalTitle ?: "",
        overview = this.overview ?: "No description available.",
        popularity = this.popularity ?: 0.0,
        releaseDate = this.releaseDate ?: "",
        video = this.video,
        mediaType = this.mediaType,
        voteCount = this.voteCount ?: 0
    )
}

