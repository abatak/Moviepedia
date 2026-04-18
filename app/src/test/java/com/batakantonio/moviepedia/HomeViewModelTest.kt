package com.batakantonio.moviepedia

import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.data.domain.repo.MovieRepository
import com.batakantonio.moviepedia.di.AppModule
import com.batakantonio.moviepedia.ui.home.HomeViewModel
import com.batakantonio.moviepedia.utils.Response
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue


@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Mocking the repository
    private val repository: MovieRepository = mock()

    private val onBoardingStore: AppModule.OnBoardingStore = mock()
    private val themeMode: AppModule.ThemeMode = mock()


    private lateinit var viewModel: HomeViewModel


    @Before
    fun setup() {
        // Creating the init block calls before creating the ViewModel
        `when`(repository.fetchUpcomingMovie())
            .thenReturn(flowOf(Response.Success(emptyList())))
        `when`(repository.fetchTrendingMovie())
            .thenReturn(flowOf(Response.Success(emptyList())))

        viewModel = HomeViewModel(repository, onBoardingStore, themeMode  )
    }

    @Test
    fun initial_state_is_correct() {
        val state = viewModel.homeState.value
        assertFalse(state.isLoading)
        assertTrue(state.upcomingMovies.isEmpty())
        assertEquals(1, viewModel.backStack.size)
    }

    @Test
    fun fetchDiscoverMovie_updates_states_with_data_on_success() = runTest {
        val movies = listOf(
            Movie(
                id = 1,
                title = "Greenland",
                backdropPath = "",
                genreIds = listOf("Action", "Drama"),
                originalLanguage = "en",
                originalTitle = "Greenland",
                overview = "",
                popularity = 7.5,
                posterPath = "",
                releaseDate = "01.01.2020.",
                mediaType = "movie",
                video = false,
                voteAverage = 6.9,
                voteCount = 1000,
                profilePath = ""
            )
        )
        `when`(repository.fetchUpcomingMovie())
            .thenReturn(flowOf(Response.Success(movies)))

        viewModel.fetchUpcomingMovie()

        advanceUntilIdle()

        val state = viewModel.homeState.value
        assertEquals(movies, state.upcomingMovies)
        assertFalse(state.isLoading)
    }

    @Test
    fun onSearchQueryChange_updates_searchQuery_flow() {
        val query = "Batman"
        viewModel.onSearchQueryChange(query)
        assertEquals(query, viewModel.searchQuery.value)
    }

    @Test
    fun search_repository_failure_updates_state_with_error() = runTest {
        val query = "Spiderman"
        val errorMessage: Throwable? = null
        `when`(repository.search(query))
            .thenReturn(flowOf(Response.Error(error = errorMessage)))

        viewModel.onSearchQueryChange(query)

        val state = viewModel.homeState.value
        assertEquals(null, state.error)
        assertFalse(state.isSearchLoading)
    }
}