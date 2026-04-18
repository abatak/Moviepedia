package com.batakantonio.moviepedia.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed class MovieScreens : NavKey {

    @Serializable
    data object Welcome : MovieScreens()

    @Serializable
    data object Home : MovieScreens()

    @Serializable
    data class Detail(val movieId: Int) : MovieScreens()

    @Serializable
    data class TvSeries(val tvId: Int) : MovieScreens()

    @Serializable
    data class Actor(val actorId: Int) : MovieScreens()

    @Serializable
    data class Director(val directorId: Int) : MovieScreens()

    @Serializable
    data object Favorites : MovieScreens()


}