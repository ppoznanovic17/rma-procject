package rs.edu.raf.rma.presentation.movies.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rs.edu.raf.rma.data.repository.MoviesRepository
import rs.edu.raf.rma.presentation.navigation.movieIdOrThrow

data class MovieDetailsState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val detail: rs.edu.raf.rma.data.model.MovieDetail? = null,
    val actors: List<rs.edu.raf.rma.data.model.CastMember> = emptyList(),
    val backdropPaths: List<String> = emptyList(),
    val firstTrailer: rs.edu.raf.rma.data.model.MovieVideo? = null,
    val isFavorite: Boolean = false,
    val isWatchlist: Boolean = false,
    val snackbarMessage: String? = null,
)

class MovieDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MoviesRepository,
) : ViewModel() {

    private val imdbId: String = savedStateHandle.movieIdOrThrow

    private val _state = MutableStateFlow(MovieDetailsState())
    val state: StateFlow<MovieDetailsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.observeMovieDetail(imdbId),
                repository.observeCast(imdbId),
                repository.observeMovieFlags(imdbId),
            ) { detail, cast, flags ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        detail = detail,
                        actors = cast.filter { member -> member.department == "Acting" },
                        isFavorite = flags.first,
                        isWatchlist = flags.second,
                        errorMessage = if (detail == null && !it.isRefreshing) it.errorMessage else null,
                    )
                }
            }.collect { }
        }
        refresh()
    }

    fun onRetry() = refresh()

    fun onClearSnackbar() {
        _state.update { it.copy(snackbarMessage = null) }
    }

    fun toggleFavorite() {
        val enabled = !_state.value.isFavorite
        viewModelScope.launch {
            repository.setFavorite(imdbId, enabled)
                .onFailure {
                    _state.update { it.copy(snackbarMessage = "Could not update Favorite") }
                }
        }
    }

    fun toggleWatchlist() {
        val enabled = !_state.value.isWatchlist
        viewModelScope.launch {
            repository.setWatchlist(imdbId, enabled)
                .onFailure {
                    _state.update { it.copy(snackbarMessage = "Could not update Watchlist") }
                }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true, isLoading = it.detail == null, errorMessage = null) }
            runCatching {
                repository.refreshMovieDetail(imdbId)
                val backdrops = repository.getMovieBackdropPaths(imdbId)
                val trailer = repository.getMovieTrailers(imdbId).firstOrNull()
                backdrops to trailer
            }.onSuccess { (backdrops, trailer) ->
                _state.update {
                    it.copy(
                        isRefreshing = false,
                        isLoading = false,
                        backdropPaths = backdrops,
                        firstTrailer = trailer,
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isRefreshing = false,
                        isLoading = false,
                        errorMessage = throwable.message ?: "Unknown error",
                    )
                }
            }
        }
    }
}
