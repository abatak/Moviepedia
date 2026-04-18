package com.batakantonio.moviepedia.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.batakantonio.moviepedia.data.movie_detail.Actor
import com.batakantonio.moviepedia.data.movie_detail.domain.MovieDetailRepository
import com.batakantonio.moviepedia.utils.collectAndHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ActorViewModel @Inject constructor(
    val repository: MovieDetailRepository
) : ViewModel() {

    private val _actorState = MutableStateFlow(ActorState())

    val actorState = _actorState.asStateFlow()

    private var id: Int = -1


    fun setActorId(id: Int) {
        if (this@ActorViewModel.id == id) return
        this@ActorViewModel.id = id
        fetchActorDetails()
    }


    fun fetchActorDetails() = viewModelScope.launch {
        if (id == -1) {
            _actorState.update {
                it.copy(isActorDetailsLoading = false, error = "Actor not found")
            }
        } else {
            repository.fetchActorDetails(id).collectAndHandle(
                onError = { error ->
                    _actorState.update {
                        it.copy(isActorDetailsLoading = false, error = error?.message)
                    }
                },
                onLoading = {
                    _actorState.update {
                        it.copy(isActorDetailsLoading = true, error = null)
                    }
                }
            ) { actor ->
                // onSuccess
                _actorState.update {
                    it.copy(isActorDetailsLoading = false, error = null, actorDetail = actor)
                }
            }
        }
    }
}


// State representation
data class ActorState(
    val actorDetail: Actor? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isActorDetailsLoading: Boolean = false
)