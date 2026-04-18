package com.batakantonio.moviepedia.ui.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.batakantonio.moviepedia.utils.TMDB

@Composable
fun TopContent(
    modifier: Modifier = Modifier,
    movie: Movie,
    isFavorite: Boolean,
    onMovieClick: (id: Int) -> Unit,
    onFavoriteClick: () -> Unit
) {

    val imageRequest = ImageRequest.Builder(LocalContext.current)
        .data("${TMDB.BASE_IMAGE_URL}${movie.posterPath}")
        .crossfade(true)
        .build()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onMovieClick(movie.id) }) {
        AsyncImage(
            model = imageRequest,
            contentDescription = "image",
            modifier = Modifier
                .matchParentSize(),
            contentScale = ContentScale.Crop,
            onError = {
                it.result.throwable.printStackTrace()
            },
            placeholder = painterResource(id = R.drawable.image_placeholder)
        )
        IconButton(
            onClick = onFavoriteClick,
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
    }
}