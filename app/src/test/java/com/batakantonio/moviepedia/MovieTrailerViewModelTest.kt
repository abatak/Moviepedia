package com.batakantonio.moviepedia

import com.batakantonio.moviepedia.data.movie_detail.MovieTrailer
import com.batakantonio.moviepedia.data.movie_detail.domain.MovieTrailerRepository
import com.batakantonio.moviepedia.ui.detail.MovieTrailerViewModel
import com.batakantonio.moviepedia.utils.Response
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull


class MovieTrailerViewModelTest {

    @get: Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: MovieTrailerRepository = mock()
    private lateinit var viewModel: MovieTrailerViewModel

    @Before
    fun setup() {
        viewModel = MovieTrailerViewModel(repository)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun fetchMovieTrailer_updates_state_with_trailers_on_success() = runTest {
        val movieId = "123"
        val isTv = false
        val mockTrailers = listOf(mock(MovieTrailer::class.java))

        `when`(repository.fetchMovieTrailer(movieId, isTv))
            .thenReturn(flowOf(Response.Success(mockTrailers)))

        viewModel.fetchMovieTrailer(movieId, isTv)

        advanceUntilIdle()

        val state = viewModel.movieTrailerState.value
        assertEquals(mockTrailers, state.movieTrailers)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }
}