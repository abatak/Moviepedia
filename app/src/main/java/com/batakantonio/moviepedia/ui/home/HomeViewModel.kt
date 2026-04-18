package com.batakantonio.moviepedia.ui.home

import android.content.SharedPreferences
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.data.domain.repo.MovieRepository
import com.batakantonio.moviepedia.di.AppModule
import com.batakantonio.moviepedia.ui.navigation.MovieScreens
import com.batakantonio.moviepedia.utils.collectAndHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import io.ktor.utils.io.ioDispatcher
import jakarta.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MovieRepository,
    private val onBoardingStore: AppModule.OnBoardingStore,
    private val themeMode: AppModule.ThemeMode
) : ViewModel() {

    var backStack = mutableStateListOf<MovieScreens>()
        private set


    private val _homeState = MutableStateFlow(HomeState())
    val homeState = _homeState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    var isSearchActive = mutableStateOf(false)

    var isSearchUpdate = false
    var isDarkTheme = mutableStateOf(themeMode.isDarkMode())
        private set

    fun toggleTheme() {
        val theme = !isDarkTheme.value
        isDarkTheme.value = theme
        themeMode.saveThemeMode(theme)
    }


    /**
     * Persists the onboarding completion status and resets the navigation stack
     * to the Home screen. This prevents the user from navigating back to the
     * onboarding pages once they have entered the main app.
     */
    fun completeOnBoarding() {
        onBoardingStore.saveStatus(true)

        // REPLACE the Welcome screen so it's gone from history
        if (backStack.isNotEmpty()) {
            backStack[0] = MovieScreens.Home
        } else {
            backStack.add(MovieScreens.Home)
        }
    }

    init {
        if (onBoardingStore.isOnBoardingComplete()) {
            backStack.add(MovieScreens.Home)
        } else {
            backStack.add(MovieScreens.Welcome)
        }




        fetchTrendingMovie()
        fetchUpcomingMovie()
        fetchTopRatedMovie()

        fetchUpcomingTvSeries()
        fetchTrendingTvSeries()
        fetchTopRatedTvSeries()

        observeSearchQuery()

    }


    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            isSearchActive.value = false
        }
    }

    fun fetchUpcomingMovie() = viewModelScope.launch {
        repository.fetchUpcomingMovie().collectAndHandle(
            onError = { error ->
                _homeState.update { it.copy(isLoading = false, error = error?.message) }

            },
            onLoading = {
                _homeState.update {
                    it.copy(isLoading = true, error = null)

                }
            }
        ) { movies ->
            _homeState.update {
                it.copy(
                    isLoading = false,
                    error = null,
                    upcomingMovies = movies
                )
            }
        }
    }

    fun fetchTrendingMovie() = viewModelScope.launch {
        repository.fetchTrendingMovie().collectAndHandle(
            onError = { error ->
                _homeState.update {
                    it.copy(isLoading = false, error = error?.message)
                }
            },
            onLoading = {
                _homeState.update {
                    it.copy(isLoading = true, error = null)
                }
            }
        ) { movies ->
            _homeState.update { it.copy(isLoading = false, error = null, trendingMovies = movies) }
        }
    }

    fun fetchTopRatedMovie() = viewModelScope.launch {
        repository.fetchTopRatedMovie().collectAndHandle(
            onError = { error ->
                _homeState.update {
                    it.copy(isLoading = false, error = error?.message)
                }
            },
            onLoading = {
                _homeState.update {
                    it.copy(isLoading = true, error = null)
                }
            }
        ) { topRated ->
            _homeState.update {
                it.copy(
                    isLoading = false,
                    error = null,
                    topRatedMovies = topRated
                )
            }
        }
    }


    fun fetchUpcomingTvSeries() = viewModelScope.launch {
        repository.fetchUpcomingTvSeries().collectAndHandle(
            onError = { error ->
                _homeState.update { it.copy(isLoading = false, error = error?.message) }

            },
            onLoading = {
                _homeState.update {
                    it.copy(isLoading = true, error = null)

                }
            }
        ) { tv ->
            _homeState.update {
                it.copy(
                    isLoading = false,
                    error = null,
                    upcomingTvSeries = tv
                )
            }
        }
    }

    fun fetchTrendingTvSeries() = viewModelScope.launch {
        repository.fetchTrendingTvSeries().collectAndHandle(
            onError = { error ->
                _homeState.update {
                    it.copy(isLoading = false, error = error?.message)
                }
            },
            onLoading = {
                _homeState.update {
                    it.copy(isLoading = true, error = null)
                }
            }
        ) { tv ->
            _homeState.update { it.copy(isLoading = false, error = null, trendingTvSeries = tv) }
        }
    }

    fun fetchTopRatedTvSeries() = viewModelScope.launch {
        repository.fetchTopRatedTvSeries().collectAndHandle(
            onError = { error ->
                _homeState.update {
                    it.copy(isLoading = false, error = error?.message)
                }
            },
            onLoading = {
                _homeState.update {
                    it.copy(isLoading = true, error = null)
                }
            }
        ) { topRated ->
            _homeState.update {
                it.copy(
                    isLoading = false,
                    error = null,
                    topRatedTvSeries = topRated
                )
            }
        }
    }

    fun search(query: String) = viewModelScope.launch {
        repository.search(query).collectAndHandle(
            onLoading = {
                _homeState.update {
                    it.copy(isSearchLoading = true, error = null)
                }
            },
            onError = { error ->
                _homeState.update {
                    it.copy(
                        isSearchLoading = false,
                        error = error?.message
                    )
                }
            }
        ) { movies ->


            val topResult = movies.firstOrNull()
            if (topResult != null && topResult.mediaType == "person") {
                fetchPersonMovies(topResult.id)
            } else {
                _homeState.update {
                    it.copy(
                        isSearchLoading = false,
                        searchResults = movies,
                        error = null
                    )
                }
            }
        }
    }

    fun fetchPersonMovies(personId: Int) = viewModelScope.launch {
        repository.fetchPersonMovies(personId = personId).collectAndHandle(
            onError = { error ->
                _homeState.update {
                    it.copy(isSearchLoading = false, error = error?.message)
                }
            },
            onLoading = {
                _homeState.update {
                    it.copy(isSearchLoading = true, error = null)
                }
            }
        ) { movies ->

            val sortedMovies = movies.sortedByDescending { it.releaseDate ?: "" }

            _homeState.update {
                it.copy(
                    isSearchLoading = false,
                    error = null,
                    searchResults = sortedMovies
                )
            }
            // Keep the search UI active so the user can see the new list
            isSearchActive.value = true
        }
    }

    fun onSearchResultClicked(movie: Movie) {
        if (movie.mediaType == "person") {
            isSearchUpdate = true
            // Update the search bar text to the person's name
            onSearchQueryChange(movie.title)
            // if it's a person, fetch their real movies
            fetchPersonMovies(movie.id)

        }
    }

    private fun observeSearchQuery() {
        viewModelScope.launch(ioDispatcher()) {
            _searchQuery
                .debounce(500)
                .collect { query ->
                    if (query.isNotBlank() && !isSearchUpdate) {
                        search(query)
                    }
                    isSearchUpdate = false
                }
        }
    }


    // State representation
    data class HomeState(
        val upcomingMovies: List<Movie> = emptyList(),
        val trendingMovies: List<Movie> = emptyList(),
        val topRatedMovies: List<Movie> = emptyList(),
        val upcomingTvSeries: List<Movie> = emptyList(),
        val trendingTvSeries: List<Movie> = emptyList(),
        val topRatedTvSeries: List<Movie> = emptyList(),
        val searchResults: List<Movie> = emptyList(),
        val error: String? = null,
        val isLoading: Boolean = false,
        val isSearchLoading: Boolean = false
    )
}

