package com.batakantonio.moviepedia.ui.home.components

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.ui.home.itemSpacing
import com.batakantonio.moviepedia.utils.TMDB

@Composable
fun MovieCoverImage(
    modifier: Modifier = Modifier,
    movie: Movie,
    isFavorite: Boolean,
    onMovieClick: ( Int, String) -> Unit,
    onFavoriteClick : (Movie) -> Unit

) {

    val imageRequest = ImageRequest.Builder(LocalContext.current)
        .data("${TMDB.BASE_IMAGE_URL}${movie.posterPath}")
        .crossfade(true)
        .build()

    Box(
        modifier = modifier
            .padding(itemSpacing)
            .size(width = 100.dp, height = 150.dp)
            .clickable{
                onMovieClick(movie.id, movie.mediaType)
            }
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = null,
            modifier = Modifier
                .matchParentSize()
                .clip(MaterialTheme.shapes.large)
                .shadow(elevation = 4.dp),
            contentScale = ContentScale.FillBounds
        )
        MovieCard(
            shapes = CircleShape,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(30.dp)
        ) {
            IconButton(onClick = {
                onFavoriteClick(movie)
            }) {
                Icon(

                    imageVector =  Icons.Outlined.Favorite,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color.Red else Color.White,
                    modifier = Modifier
                        .padding(4.dp)
                        .size(18.dp)
                )
            }

        }
        Surface(
            modifier = Modifier
                .align (Alignment.BottomCenter)
                .fillMaxWidth(),
            color = Color.Black.copy(0.8f),
            contentColor = Color.White,
            shape = RoundedCornerShape(
                bottomEnd = 16.dp,
                bottomStart = 16.dp
            )
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth()
                    // Applies an animated marquee effect to the modified content
                    // if it's too wide to fit in the available space. No overflowing.
                    .basicMarquee()
            ) {
                Text(text = movie.title)
            }
        }
    }
}

