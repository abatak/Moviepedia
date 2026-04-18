package com.batakantonio.moviepedia.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.batakantonio.moviepedia.data.movie_detail.MovieTrailer
import com.batakantonio.moviepedia.data.movie_detail.domain.MovieTrailerRepository
import com.batakantonio.moviepedia.utils.collectAndHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieTrailerViewModel @Inject constructor(
    val repository: MovieTrailerRepository
) : ViewModel() {

    private val _movieTrailerState = MutableStateFlow(MovieTrailerState())
    val movieTrailerState = _movieTrailerState.asStateFlow()

    private var currentMovieId: String? = null
    private var isTv: Boolean = false


    fun fetchMovieTrailer(movieId: String, isTv: Boolean) {
        if (currentMovieId == movieId &&  this.isTv == isTv) return
        currentMovieId = movieId

        currentMovieId = movieId
        this.isTv = isTv

        viewModelScope.launch {
            repository.fetchMovieTrailer(movieId, isTv).collectAndHandle(
                onError = { error ->
                    _movieTrailerState.update {
                        it.copy(
                            isLoading = false,
                            error = error?.message ?: "Failed to load trailer"
                        )
                    }
                },
                onLoading = {
                    _movieTrailerState.update {
                        it.copy(isLoading = true, error = null)
                    }
                }
            ) { movieTrailer ->
                // onSuccess
                _movieTrailerState.update {
                    it.copy(movieTrailers = movieTrailer, isLoading = false, error = null)
                }
            }
        }
    }

}

// Helper for YouTube trailer
fun MovieTrailerState.getYoutubeKey(): String? {
    return movieTrailers.firstOrNull { it.site == "YouTube" && it.official && (it.type == "Trailer" || it.type == "Teaser" ) }?.key
}




// State representation
data class MovieTrailerState(
    val movieTrailers: List<MovieTrailer> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)
