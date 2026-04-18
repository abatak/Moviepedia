package com.batakantonio.moviepedia.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.data.movie_detail.domain.MovieDetailRepository
import com.batakantonio.moviepedia.data.movie_detail.domain.model.MovieDetail
import com.batakantonio.moviepedia.utils.collectAndHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class DetailViewModel @Inject constructor(
    val repository: MovieDetailRepository,
) : ViewModel() {

    private val _detailState = MutableStateFlow(DetailState())
    val detailState = _detailState.asStateFlow()


   private var id: Int = -1
    private var isTvSeries: Boolean = false

    fun setMovieId(id: Int, isTv: Boolean) {
        if (this@DetailViewModel.id == id && this@DetailViewModel.isTvSeries == isTv) return

        this@DetailViewModel.id = id
        this@DetailViewModel.isTvSeries = isTv


        fetchMovieDetail()
    }

    fun fetchMovieDetail() = viewModelScope.launch {
        if (id == -1) {
            _detailState.update {
                it.copy(isLoading = false, error = "Movie not found")
            }
        } else {
            repository.fetchDetail(id, isTvSeries).collectAndHandle(
                onError = { error ->
                    _detailState.update {
                        it.copy(isLoading = false, error = error?.message)
                    }
                },
                onLoading = {
                    _detailState.update {
                        it.copy(isLoading = true, error = null)
                    }
                }
            ) { movieDetail ->
                // onSuccess
                _detailState.update {
                    it.copy(isLoading = false, error = null, movieDetail = movieDetail)
                }
            }
        }
    }

    fun fetchSimilarContent() = viewModelScope.launch {

        if (id == -1) return@launch

        val content = if (isTvSeries) {
            repository.fetchSimilarTvSeries(id)
        } else {
            repository.fetchSimilarMovies(id)
        }

        content.collectAndHandle(
            onError = {error ->
                _detailState.update {
                    it.copy(isMovieLoading = false, error = error?.message)
                }
            },

            onLoading = {
                _detailState.update {
                    it.copy(isMovieLoading = true, error = null)
                }
            }
        ) { items->
            // onSuccess
            _detailState.update {
                it.copy(isMovieLoading = false, error = null, movies = items, tvSeries = items )
            }
        }
    }
}

// State representation
data class DetailState(
    val movieDetail: MovieDetail? = null,
    val movies: List<Movie> = emptyList(),
    val tvSeries: List<Movie> = emptyList(),
    val items: List<Movie> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isMovieLoading: Boolean = true
)




