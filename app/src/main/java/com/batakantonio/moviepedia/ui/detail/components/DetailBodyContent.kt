package com.batakantonio.moviepedia.ui.detail.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.data.movie_detail.domain.model.MovieDetail
import com.batakantonio.moviepedia.data.movie_detail.domain.model.Review
import com.batakantonio.moviepedia.ui.home.components.MovieCoverImage
import com.batakantonio.moviepedia.ui.home.defaultPadding
import com.batakantonio.moviepedia.ui.home.itemSpacing
import kotlinx.coroutines.launch

@Composable
fun DetailBodyContent(
    modifier: Modifier = Modifier,
    movieDetail: MovieDetail,
    movies: List<Movie>,
    isTv: Boolean,
    isMovieLoading: Boolean,
    favoriteIds: Set<Int>,
    onFavoriteClick: (Movie) -> Unit,
    fetchMovies: () -> Unit,
    onMovieClick: (id: Int, type: String) -> Unit,
    onActorClick: (Int) -> Unit,
    onDirectorClick: (Int) -> Unit

) {

    val coroutineScope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()


    LazyColumn(modifier.fillMaxSize()) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(defaultPadding)
                ) {

                    // Genres
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        movieDetail.genreIds.forEachIndexed { index, genreText ->
                            Text(
                                text = genreText,
                                modifier = Modifier
                                    .padding(6.dp),
                                maxLines = 1,
                                style = MaterialTheme.typography.bodySmall
                            )
                            // Show divider after all except the last item
                            if (index != movieDetail.genreIds.lastIndex) {
                                Text(
                                    text = " \u2022 ",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(itemSpacing))

                    // Title
                    Text(
                        text = movieDetail.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(itemSpacing))

                    // Overview
                    Text(
                        text = movieDetail.overview,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(24.dp))


                    // Directors
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = itemSpacing),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Directors",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LazyRow {
                        items(movieDetail.directors,
                            key = { it.id}) { director ->
                            DirectorItem(
                                cast = director,
                                modifier = Modifier
                                    .padding(defaultPadding)
                                    .clickable { onDirectorClick(director.id) }
                            )
                        }
                    }


                    Spacer(modifier = Modifier.height(itemSpacing))


                    // Cast & Crew
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = itemSpacing),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cast & Crew",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        IconButton(onClick = {
                            coroutineScope.launch {
                                val nextIndex = (lazyListState.firstVisibleItemIndex + 1)
                                    .coerceAtMost(movieDetail.cast.lastIndex)
                                lazyListState.animateScrollToItem(nextIndex)
                            }
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Cast & Crew"
                            )
                        }
                    }

                    // Actors
                    LazyRow(state = lazyListState) {
                        items(movieDetail.cast) {
                            ActorItem(
                                cast = it,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(defaultPadding)
                                    .clickable { onActorClick(it.id) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(itemSpacing))

                    // Languages and production countries
                    MovieInfoItem(
                        infoItem = movieDetail.language,
                        title = "Spoken languages:"
                    )

                    Spacer(modifier = Modifier.height(itemSpacing))

                    MovieInfoItem(
                        infoItem = movieDetail.productionCountry,
                        title = "Production countries:"
                    )

                    Spacer(modifier = Modifier.height(itemSpacing))

                    // Duration
                    MovieInfoItem(
                        infoItem = listOf(movieDetail.runTime),
                        title = "Duration:"
                    )

                    Spacer(modifier = Modifier.height(itemSpacing))


                    // Reviews title
                    Text(
                        text = "Reviews",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(itemSpacing))

                    // Reviews body
                    Review(reviews = movieDetail.reviews)

                    Spacer(modifier = Modifier.height(itemSpacing))

                    // More like this
                    MoreLikeThis(
                        fetchSimilarMovies = fetchMovies,
                        isMovieLoading = isMovieLoading,
                        movies = movies,
                        currentId = movieDetail.id,
                        onMovieClick = { id, type ->
                            onMovieClick(id, type)
                        },
                        isTv = isTv,
                        favoriteIds = favoriteIds,
                        onFavoriteClick = { movie ->
                            // Create a copy of the movie object with the CORRECT mediaType
                            val movieWithType = movie.copy(
                                mediaType = if (isTv) "tv" else "movie"
                            )
                            onFavoriteClick(movieWithType)
                        }
                    )
                }
            }
        }
    }
}


@Composable
fun MoreLikeThis(
    modifier: Modifier = Modifier,
    fetchSimilarMovies: () -> Unit,
    isMovieLoading: Boolean,
    currentId: Int,
    isTv: Boolean,
    favoriteIds: Set<Int>,
    movies: List<Movie>,
    onMovieClick: (id:Int, type: String) -> Unit,
    onFavoriteClick: (Movie) -> Unit
) {
    // Executed only once
    LaunchedEffect(currentId) {
        fetchSimilarMovies()
    }

    Column(modifier) {
        Text(
            text = "More like this",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        LazyRow {
            item {
                AnimatedVisibility(visible = isMovieLoading) {
                    CircularProgressIndicator()
                }
            }
            items(movies) {movie ->
                MovieCoverImage(
                    movie = movie,
                    onMovieClick = { id, type ->
                        val forceType = if (isTv) "tv" else "movie"
                        onMovieClick(id, forceType)
                    },
                    isFavorite = favoriteIds.contains(movie.id),
                    onFavoriteClick = { onFavoriteClick(movie)}
                    )
            }
        }
    }
}

@Composable
fun MovieInfoItem(infoItem: List<String>, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(6.dp))
        infoItem.forEachIndexed {index, item ->
            val separator = if (index < infoItem.lastIndex) "/" else ""
            Text(
                text = "$item$separator",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
        }
    }
}

@Composable
fun Review(
    reviews: List<Review>
) {
    val (viewMore, setViewMore) = remember {
        mutableStateOf(false)
    }
    // show only three reviews or lower by default
    val defaultReview =
        if (reviews.size > 3) reviews.take(3) else reviews
    // show more when user needs more review
    val movieReviews = if (viewMore) reviews else defaultReview
    val btnText = if (viewMore) "Collapse" else "More..."
    Column {
        movieReviews.forEach { review ->
            ReviewItem(review = review)
            Spacer(modifier = Modifier.height(itemSpacing))
            HorizontalDivider(modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(itemSpacing))
        }
        //
        TextButton(onClick = { setViewMore(!viewMore) }) {
            Text(
                text = btnText,
                color = Color.Cyan
            )
        }
    }
}


