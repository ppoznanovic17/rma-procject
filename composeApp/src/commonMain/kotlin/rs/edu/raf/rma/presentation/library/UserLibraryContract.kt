package rs.edu.raf.rma.presentation.library

import rs.edu.raf.rma.data.model.Movie

interface UserLibraryContract {
    data class UiState(
        val isLoading: Boolean = true,
        val movies: List<Movie> = emptyList(),
        val errorMessage: String? = null,
        val snackbarMessage: String? = null,
    )

    sealed class UiEvent {
        data object Refresh : UiEvent()
        data class Remove(val movieId: String) : UiEvent()
        data object ClearSnackbar : UiEvent()
    }
}
