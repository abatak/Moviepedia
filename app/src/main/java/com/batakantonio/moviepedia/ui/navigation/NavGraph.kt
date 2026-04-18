package com.batakantonio.moviepedia.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.batakantonio.moviepedia.data.favorites.data.domain.presentation.FavoritesLists
import com.batakantonio.moviepedia.ui.detail.MovieDetailScreen
import com.batakantonio.moviepedia.ui.detail.components.ActorDetail
import com.batakantonio.moviepedia.ui.home.HomeScreen
import com.batakantonio.moviepedia.ui.home.HomeViewModel
import com.batakantonio.moviepedia.ui.home.OnBoardingPage
import com.batakantonio.moviepedia.ui.theme.MoviepediaTheme

@Composable
fun NavGraph(
    viewModel: HomeViewModel = hiltViewModel(),
    onMovieClick: (Int, String) -> Unit
) {
    val isDarkMode by viewModel.isDarkTheme

    MoviepediaTheme(darkTheme = isDarkMode) {
        NavDisplay(
            backStack = viewModel.backStack,
            onBack = { viewModel.backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {

                // -- WELCOME SCREEN --
                entry<MovieScreens.Welcome> {
                    OnBoardingPage(onNavigate = { viewModel.completeOnBoarding() })
                }

                // --- HOME SCREEN ---
                entry<MovieScreens.Home> {
                    HomeScreen(
                        homeViewModel = viewModel,
                        onMovieClick = { id, type -> onMovieClick(id, type) },
                        onClick = { viewModel.backStack.add(MovieScreens.Favorites) },
                        onThemeChanged = { viewModel.toggleTheme() },
                        isDarkTheme = isDarkMode

                    )
                }

                // --- MOVIE DETAIL SCREEN ---
                entry<MovieScreens.Detail> { key ->
                    MovieDetailScreen(
                        movieId = key.movieId,

                        isTv = false,
                        onNavigateUp = { viewModel.backStack.removeLastOrNull() },
                        onActorClick = { actorId ->
                            viewModel.backStack.add(
                                MovieScreens.Actor(
                                    actorId
                                )
                            )
                        },
                        onMovieClick = { id, type ->
                            val destination = if (type.equals("tv", ignoreCase = true)) {
                                MovieScreens.TvSeries(id)
                            } else {
                                MovieScreens.Detail(id)
                            }

                            viewModel.backStack.add(destination)
                        },
                        onDirectorClick = { directorId ->
                            viewModel.backStack.add(
                                MovieScreens.Director(
                                    directorId
                                )
                            )
                        },
                    )
                }

                // --- TV SERIES DETAIL SCREEN ---
                entry<MovieScreens.TvSeries> { key ->
                    MovieDetailScreen(
                        movieId = key.tvId,
                        isTv = true,

                        onNavigateUp = { viewModel.backStack.removeLastOrNull() },
                        onActorClick = { actorId ->
                            viewModel.backStack.add(
                                MovieScreens.Actor(
                                    actorId
                                )
                            )
                        },
                        onMovieClick = { id, type ->
                            val destination = if (type.equals("tv", ignoreCase = true)) {
                                MovieScreens.TvSeries(id)
                            } else {
                                MovieScreens.Detail(id)
                            }

                            viewModel.backStack.add(destination)
                        },
                        onDirectorClick = { directorId ->
                            viewModel.backStack.add(
                                MovieScreens.Director(
                                    directorId
                                )
                            )
                        },
                    )
                }

                // --- ACTOR/DIRECTOR SCREENS ---
                entry<MovieScreens.Actor> { key ->
                    ActorDetail(
                        actorId = key.actorId,
                        onNavigateUp = { viewModel.backStack.removeLastOrNull() })
                }
                entry<MovieScreens.Director> { key ->
                    ActorDetail(
                        actorId = key.directorId,
                        onNavigateUp = { viewModel.backStack.removeLastOrNull() })
                }

                // --- FAVORITES SCREEN ---
                entry<MovieScreens.Favorites> {
                    FavoritesLists(
                        onNavigateUp = { viewModel.backStack.removeLastOrNull() },
                        onMovieClick = { id, type ->
                            val destination = if (type.equals("tv", ignoreCase = true)) {
                                MovieScreens.TvSeries(id)
                            } else {
                                MovieScreens.Detail(id)
                            }

                            viewModel.backStack.add(destination)
                        }
                    )
                }
            }
        )
    }
}


