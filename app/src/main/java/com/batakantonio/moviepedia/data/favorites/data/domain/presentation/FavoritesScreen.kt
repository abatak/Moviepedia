package com.batakantonio.moviepedia.data.favorites.data.domain.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.batakantonio.moviepedia.data.favorites.data.local.toMovie
import com.batakantonio.moviepedia.ui.home.components.TopContent


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesLists(
    onNavigateUp: () -> Unit,
    onMovieClick: (Int, String) -> Unit,
    viewModel: FavoriteViewModel = hiltViewModel()
) {

    val favoriteMovies by viewModel.favoriteMovies.collectAsStateWithLifecycle()

    // State to control the visibility of the dialog
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    // Confirmation Dialog
    // If 'showDeleteConfirmation' is set 'true' it will appear on the screen immediately
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false }, // ensures the dialog closes
            title = { Text(text = "Delete All Favorites") },
            text = { Text(text = "Are you sure you want to delete all your favorite movies?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAllFavorites()
                        showDeleteConfirmation =
                            false // sets the state to 'false' to close the dialog
                    }
                ) {
                    Text(text = "Yes", color = Color.White)
                }
            },

            dismissButton = {
                TextButton(onClick = {
                    showDeleteConfirmation = false
                }) {
                    Text(text = "No")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Favorites") },
                windowInsets = WindowInsets(
                    0,
                    0,
                    0,
                    0
                ), // Removes the automatic status bar gap
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (favoriteMovies.isNotEmpty()) {
                        IconButton(onClick = {
                            showDeleteConfirmation = true
                        }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Delete All"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPaddings ->

        Column(modifier = Modifier.padding(innerPaddings)) {

            //TabRow
            val tabs = listOf("Movies", "TV Series")
            var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

            PrimaryTabRow(
                selectedTabIndex = selectedTabIndex,
                indicator = {
                    TabRowDefaults.PrimaryIndicator(
                        modifier = Modifier.tabIndicatorLayout { measurable, constraints, tabPositions ->
                            val currentTab = tabPositions[selectedTabIndex]
                            val placeable = measurable.measure(
                                constraints.copy(
                                    minWidth = currentTab.width.roundToPx(),
                                    maxWidth = currentTab.width.roundToPx()
                                )
                            )
                            layout(placeable.width, placeable.height) {
                                placeable.placeRelative(currentTab.left.roundToPx(), 0)
                            }
                        },
                        height = 4.dp,
                        color = Color(0xFF6666FF)
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF6666FF),
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            val filteredMovies = favoriteMovies.filter {
                if (selectedTabIndex == 0) {
                    it.mediaType.equals("movie", ignoreCase = true)
                } else {
                    it.mediaType.equals("tv", ignoreCase = true)
                }
            }

            if (filteredMovies.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No favorites yet.", style = MaterialTheme.typography.bodyLarge)

                }

            } else {
                // Vertical scrolling with horizontal columns
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3), // Divide space equally on each phone
                    modifier = Modifier
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredMovies, key = { it.movieId }) { favoriteItem ->
                        TopContent(
                            modifier = Modifier
                                .size(width = 120.dp, height = 170.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            movie = favoriteItem.toMovie(),
                            isFavorite = true,
                            onMovieClick = { clickedId ->

                                val typeToNavigate = if (selectedTabIndex == 0) "movie" else "tv"
                                onMovieClick(clickedId, typeToNavigate)
                            },
                            onFavoriteClick = { viewModel.deleteOneFavorite(favoriteItem) }
                        )
                    }
                }
            }
        }
    }
}


