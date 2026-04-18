package com.batakantonio.moviepedia.ui.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.batakantonio.moviepedia.R
import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.data.movie_detail.domain.model.MovieDetail
import com.batakantonio.moviepedia.ui.home.components.MovieCard
import com.batakantonio.moviepedia.ui.home.defaultPadding
import com.batakantonio.moviepedia.ui.home.itemSpacing
import com.batakantonio.moviepedia.utils.TMDB

@Composable
fun DetailTopContent(
    modifier: Modifier = Modifier,
    movieDetail: MovieDetail,
    trailerKey: String?,
    onNavigateUpToTrailer: (String) -> Unit,
    onFavoriteClick: (Movie) -> Unit,
    isFavorite: Boolean
) {
    val imageRequest = ImageRequest.Builder(LocalContext.current)
        .data("${TMDB.BASE_IMAGE_URL}${movieDetail.posterPath}")
        .crossfade(true)
        .build()
    Box(modifier = modifier.fillMaxWidth()) {
        AsyncImage(
            model = imageRequest,
            contentDescription = null,
            modifier = Modifier
                .matchParentSize(),
            contentScale = ContentScale.Crop,
            onError = {
                it.result.throwable.printStackTrace()
            },
            placeholder = painterResource(R.drawable.image_placeholder)
        )

        // Favorite button
        IconButton(
            onClick = {
                val movie = Movie(
                    backdropPath = movieDetail.backdropPath,
                    genreIds = movieDetail.genreIds,
                    id = movieDetail.id,
                    originalLanguage = movieDetail.originalLanguage,
                    originalTitle = movieDetail.originalTitle,
                    overview = movieDetail.overview,
                    popularity = movieDetail.popularity,
                    posterPath = movieDetail.posterPath,
                    profilePath = movieDetail.posterPath,
                    releaseDate = movieDetail.releaseDate,
                    title = movieDetail.title,
                    mediaType = movieDetail.runTime,
                    video = movieDetail.video,
                    voteAverage = movieDetail.voteAverage,
                    voteCount = movieDetail.voteCount
                )
                onFavoriteClick(movie)
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(2.dp)
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Toggle Favorite",
                tint = if (isFavorite) Color.Red else Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        MovieDetailComponent(
            rating = movieDetail.voteAverage,
            releaseDate = movieDetail.releaseDate,
            onNavigateUpToTrailer = {
                trailerKey?.let { onNavigateUpToTrailer(it) }
            },
            modifier = Modifier
                .align(Alignment.BottomStart),
        )
    }
}

@Composable
private fun MovieDetailComponent(
    modifier: Modifier = Modifier,
    rating: Double,
    onNavigateUpToTrailer: () -> Unit,
    releaseDate: String,

    ) {

    Column(modifier) {
        MovieCard(
            modifier = Modifier.padding(horizontal = defaultPadding)
        ) {

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                // Rating and release date
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Filled.StarRate,
                        contentDescription = "Rating",
                        tint = Color.Yellow
                    )

                    Spacer(modifier = Modifier.width(itemSpacing))
                    Text(text = rating.toString())

                    Spacer(modifier = Modifier.width(itemSpacing))

                    VerticalDivider(modifier = Modifier.height(12.dp))

                    Spacer(modifier = Modifier.width(itemSpacing))

                    Text(
                        text = "Release date: $releaseDate",
                        modifier = Modifier
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        maxLines = 1
                    )
                }

                // Watch trailer
                Row(
                    modifier.fillMaxWidth()
                ) {
                    Card(
                        onClick = onNavigateUpToTrailer,
                        modifier = Modifier.fillMaxWidth(),
                        shape = ShapeDefaults.Medium,
                        colors = CardColors(
                            containerColor = Color.DarkGray,
                            contentColor = Color.White,
                            disabledContentColor = Color.White,
                            disabledContainerColor = Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                modifier.padding(start = 12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Watch trailer")
                        }
                    }
                }
            }
        }
    }
}
