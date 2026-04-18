package com.batakantonio.moviepedia

import com.batakantonio.moviepedia.data.movie_detail.domain.MovieDetailRepository
import com.batakantonio.moviepedia.data.movie_detail.domain.model.MovieDetail
import com.batakantonio.moviepedia.ui.detail.DetailViewModel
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
import kotlin.test.assertNull


class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: MovieDetailRepository = mock()
    private lateinit var viewModel: DetailViewModel

    @Before
    fun setup() {
        viewModel = DetailViewModel(repository)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun setMovieId_with_negative_id_should_update_state_with_error() = runTest {

        viewModel.setMovieId(-1, false)

        viewModel.fetchMovieDetail()

        advanceUntilIdle()

        val state = viewModel.detailState.value
        assertEquals("Movie not found", state.error)
        assertFalse(state.isLoading)
    }


    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun fetchMovieDetail_updates_state_with_data_on_success() = runTest {
        val movieId = 1
        val isTv = false
        val mockDetail: MovieDetail = mock()



        `when`(repository.fetchDetail(movieId, isTv))
            .thenReturn(flowOf(Response.Success(mockDetail)))


        viewModel.setMovieId(movieId, isTv)

        advanceUntilIdle()

        val state = viewModel.detailState.value
        assertEquals(mockDetail, state.movieDetail)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }
}