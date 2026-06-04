package rs.edu.raf.rma.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rs.edu.raf.rma.data.repository.MoviesRepository
import rs.edu.raf.rma.data.repository.UserDataRepository

class FavoritesViewModel(
    private val userDataRepository: UserDataRepository,
    private val moviesRepository: MoviesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(UserLibraryContract.UiState())
    val state: StateFlow<UserLibraryContract.UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            userDataRepository.observeFavorites().collect { movies ->
                _state.update {
                    it.copy(movies = movies, isLoading = false, errorMessage = null)
                }
            }
        }
        onEvent(UserLibraryContract.UiEvent.Refresh)
    }

    fun onEvent(event: UserLibraryContract.UiEvent) {
        when (event) {
            UserLibraryContract.UiEvent.Refresh -> refresh()
            is UserLibraryContract.UiEvent.Remove -> remove(event.movieId)
            UserLibraryContract.UiEvent.ClearSnackbar ->
                _state.update { it.copy(snackbarMessage = null) }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { userDataRepository.refreshFavorites() }
                .onFailure { throwable ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Could not sync favorites",
                        )
                    }
                }
                .onSuccess {
                    _state.update { it.copy(isLoading = false) }
                }
        }
    }

    private fun remove(movieId: String) {
        viewModelScope.launch {
            moviesRepository.setFavorite(movieId, enabled = false)
                .onSuccess { refresh() }
                .onFailure {
                    _state.update { it.copy(snackbarMessage = "Could not remove favorite") }
                }
        }
    }
}
