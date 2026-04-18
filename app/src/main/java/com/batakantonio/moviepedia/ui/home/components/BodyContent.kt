package com.batakantonio.moviepedia.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.batakantonio.moviepedia.data.domain.Movie

@Composable
fun BodyContent(
    modifier: Modifier = Modifier,
    upcomingMovies: List<Movie>,
    topRatedMovies: List<Movie>,
    favoritesIds: Set<Int>, // Ids for hearts, which hearts to fill
    trendingMovies: List<Movie>,
    onMovieClick: (id: Int, type: String) -> Unit,
    onFavoriteClick: (Movie) -> Unit
) {


    val upcomingLazyListState = rememberLazyListState()
    val trendingLazyList = rememberLazyListState()
    val topRatedLazyList = rememberLazyListState()

    LazyColumn(modifier = modifier.fillMaxSize()) {
        item {
            // Upcoming movies
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Upcoming Releases",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))


            LazyRow(state = upcomingLazyListState) {
                items(
                    items = upcomingMovies,
                    key = { it.id }) { movie ->
                    MovieCoverImage(
                        movie = movie,
                        isFavorite = favoritesIds.contains(movie.id),
                        onMovieClick = onMovieClick,
                        onFavoriteClick = { onFavoriteClick(movie) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(30.dp))

            // Trending movies
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Trending now",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(40.dp))

            }
            LazyRow(state = trendingLazyList) {
                items(
                    items = trendingMovies,
                    key = { it.id }) { movie ->
                    MovieCoverImage(
                        movie = movie,
                        isFavorite = favoritesIds.contains(movie.id),
                        onMovieClick = onMovieClick,
                        onFavoriteClick = { onFavoriteClick(movie) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(30.dp))


            // TopRated movies
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Top Rated",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(40.dp))

            }
            LazyRow(state = topRatedLazyList) {
                items(
                    items = topRatedMovies,
                    key = { it.id }) { movie ->
                    MovieCoverImage(
                        movie = movie,
                        isFavorite = favoritesIds.contains(movie.id),
                        onMovieClick = onMovieClick,
                        onFavoriteClick = { onFavoriteClick(movie) }
                    )
                }
            }
        }
    }
}





