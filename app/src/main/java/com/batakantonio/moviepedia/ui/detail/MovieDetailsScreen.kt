@file:Suppress("COMPOSE_APPLIER_CALL_MISMATCH")

package com.batakantonio.moviepedia.ui.detail

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.batakantonio.moviepedia.data.favorites.data.domain.presentation.FavoriteViewModel
import com.batakantonio.moviepedia.ui.components.LoadingView
import com.batakantonio.moviepedia.ui.detail.components.DetailBodyContent
import com.batakantonio.moviepedia.ui.detail.components.DetailTopContent

@Composable
fun MovieDetailScreen(
    modifier: Modifier = Modifier,
    movieId: Int,
    isTv: Boolean,
    movieDetailViewModel: DetailViewModel = hiltViewModel(),
    trailerViewModel: MovieTrailerViewModel = hiltViewModel(),
    favoriteViewModel: FavoriteViewModel = hiltViewModel(),
    onNavigateUp: () -> Unit,
    onMovieClick: (id: Int, type: String) -> Unit,
    onDirectorClick: (Int) -> Unit,
    onActorClick: (Int) -> Unit,
) {

    val state by movieDetailViewModel.detailState.collectAsStateWithLifecycle()
    val trailerState by trailerViewModel.movieTrailerState.collectAsStateWithLifecycle()

    val favoriteIds by favoriteViewModel.favoriteIds.collectAsStateWithLifecycle()
    val isFavorite = favoriteIds.contains(movieId)


    val context = LocalContext.current

    val videoKey = trailerState.getYoutubeKey()

    Box(modifier = modifier.fillMaxSize()) {

        // Fetches movie details and trailers whenever the ID changes.
        LaunchedEffect(movieId, isTv) {
            movieDetailViewModel.setMovieId(movieId, isTv)
        }

        LaunchedEffect(movieId, isTv) {
            trailerViewModel.fetchMovieTrailer(movieId.toString(), isTv)
        }

        // Error text at top
        AnimatedVisibility(state.error != null) {
            state.error?.let { errorText ->
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 2,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }

        // Main content
        AnimatedVisibility(visible = !state.isLoading && state.error == null) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val boxHeight = maxHeight
                val topItemHeight = boxHeight * 0.4f
                val bodyItemHeight = boxHeight * 0.6f

                state.movieDetail?.let { movieDetail ->
                    // Top content
                    DetailTopContent(
                        movieDetail = movieDetail,
                        trailerKey = trailerState.getYoutubeKey(),
                        onNavigateUpToTrailer = {
                            if (videoKey != null)
                                launchYouTube(context, videoKey)
                        },
                        modifier = Modifier
                            .height(topItemHeight)
                            .align(Alignment.TopCenter),
                        onFavoriteClick = { movie ->
                            favoriteViewModel.toggleFavorite(movie, isTv)
                            },
                        isFavorite = isFavorite,
                    )

                    // Bottom content
                    DetailBodyContent(
                        movieDetail = movieDetail,
                        movies = state.movies,
                        isMovieLoading = state.isMovieLoading,
                        isTv = isTv,
                        fetchMovies = movieDetailViewModel::fetchSimilarContent,
                        onMovieClick = { id, type ->
                                onMovieClick(id, type)
                        },
                        onDirectorClick = onDirectorClick,
                        favoriteIds = favoriteIds,
                        onFavoriteClick = { movie ->
                            favoriteViewModel.toggleFavorite(movie, isTv)
                        },
                        onActorClick = onActorClick,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .height(bodyItemHeight)
                    )
                }
            }
        }

        // Back button always visible
        IconButton(
            onClick = { onNavigateUp() },
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Default.ArrowBack,
                contentDescription = "Back Arrow"
            )
        }
        // Loading overlay
        LoadingView(isLoading = state.isLoading)
    }
}

// Helper class to navigate to YouTube directly
fun launchYouTube(context: Context, videoId: String) {
    val appIntent = Intent(
        Intent.ACTION_VIEW,
        "vnd.youtube:$videoId".toUri()
    )
    val webIntent = Intent(
        Intent.ACTION_VIEW,
        "https://www.youtube.com/watch?v=$videoId".toUri()
    )

    try {
        context.startActivity(appIntent)
    } catch (e: Exception) {
        context.startActivity(webIntent)
    }
}
