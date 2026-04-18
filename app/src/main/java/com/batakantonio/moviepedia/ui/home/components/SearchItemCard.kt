package com.batakantonio.moviepedia.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.batakantonio.moviepedia.data.domain.Movie

@Composable
fun SearchItemCard(
    movie: Movie,
    onMovieClick: () -> Unit
) {
    TextButton(
        onClick = onMovieClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Small Poster Image
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w92${movie.posterPath}", // Use small width 'w92'
                contentDescription = null,
                modifier = Modifier
                    .size(width = 40.dp, height = 60.dp)
                    .clip(ShapeDefaults.Small)
                    .background(Color.Gray),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            // 2. Info Section
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movie.title,
                    color = Color.White,
                    maxLines = 1,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                
                // Show Year and Type
                val date = movie.releaseDate
                val year = if (!date.isNullOrBlank() && date.length >= 4) {
                    date.take(4)
                } else {
                    ""
                }

                val type = when(movie.mediaType.lowercase()) {
                    "tv" -> "Tv Show"
                    "person" -> "Person"
                    else -> "Movie"
                }
                
                Text(
                    text = "$type ${if (year.isNotEmpty()) "• $year" else ""}",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            Icon(
                imageVector = Icons.AutoMirrored.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}