package com.batakantonio.moviepedia

import com.batakantonio.moviepedia.data.movie_detail.Actor
import com.batakantonio.moviepedia.data.movie_detail.domain.MovieDetailRepository
import com.batakantonio.moviepedia.ui.detail.ActorViewModel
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


class ActorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: MovieDetailRepository = mock()

    private lateinit var viewModel: ActorViewModel

    @Before
    fun setup() {
        viewModel = ActorViewModel(repository)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun fetchActorDetails_updates_state_with_data_on_success() = runTest {
        val movieId = 1
        val mockActor: Actor = mock()

        viewModel.setActorId(movieId)


        `when`(repository.fetchActorDetails(movieId))
            .thenReturn(flowOf(Response.Success(mockActor)))

        viewModel.fetchActorDetails()

        advanceUntilIdle()

        val state = viewModel.actorState.value
        assertEquals(mockActor, state.actorDetail)
        assertFalse(state.isActorDetailsLoading)
        assertNull(state.error)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun setActorId_with_negative_id_should_update_state_with_error() = runTest {

        viewModel.setActorId(-1)
        viewModel.fetchActorDetails()

        advanceUntilIdle()

        val state = viewModel.actorState.value
        assertEquals("Actor not found", state.error)
        assertFalse(state.isActorDetailsLoading)
    }
}