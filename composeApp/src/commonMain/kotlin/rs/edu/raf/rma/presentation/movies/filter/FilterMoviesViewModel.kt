package rs.edu.raf.rma.presentation.movies.filter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import rs.edu.raf.rma.data.model.MovieFilters
import rs.edu.raf.rma.data.repository.MoviesRepository

class FilterMoviesViewModel(
    private val repository: MoviesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FilterMoviesState())
    val state: StateFlow<FilterMoviesState> = _state.asStateFlow()

    init {
        onIntent(FilterMoviesIntent.LoadGenres)
    }

    fun setInitialFilters(filters: MovieFilters) {
        _state.value = _state.value.copy(
            query = filters.query,
            selectedGenreId = filters.selectedGenreId,
            minYear = filters.minYear,
            maxYear = filters.maxYear,
            minRating = filters.minRating?.toFloat() ?: 0f
        )
    }

    fun onIntent(intent: FilterMoviesIntent) {
        when (intent) {
            is FilterMoviesIntent.LoadGenres -> loadGenres()
            is FilterMoviesIntent.ApplyFilters -> {
                _state.value = _state.value.copy(
                    query = intent.filters.query,
                    selectedGenreId = intent.filters.selectedGenreId,
                    minYear = intent.filters.minYear,
                    maxYear = intent.filters.maxYear,
                    minRating = intent.filters.minRating?.toFloat() ?: 0f
                )
            }
            is FilterMoviesIntent.ClearAll -> {
                _state.value = _state.value.copy(
                    query = "",
                    selectedGenreId = null,
                    minYear = null,
                    maxYear = null,
                    minRating = 0f,
                    errorMessage = null
                )
            }
        }
    }

    fun onSearchChanged(value: String) {
        _state.value = _state.value.copy(query = value)
    }

    fun onGenreSelected(genreId: Int?) {
        _state.value = _state.value.copy(selectedGenreId = genreId)
    }

    fun onYearRangeChanged(minYear: Int, maxYear: Int) {
        _state.value = _state.value.copy(
            minYear = minYear,
            maxYear = maxYear
        )
    }

    fun onRatingChanged(value: Float) {
        _state.value = _state.value.copy(minRating = value)
    }

    fun buildFilters(): MovieFilters {
        return MovieFilters(
            query = _state.value.query,
            selectedGenreId = _state.value.selectedGenreId,
            minYear = _state.value.minYear,
            maxYear = _state.value.maxYear,
            minRating = _state.value.minRating.toDouble().takeIf { it > 0.0 }
        )
    }

    private fun loadGenres() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoadingGenres = true,
                errorMessage = null
            )

            runCatching {
                repository.getGenres()
            }.onSuccess { genres ->
                _state.value = _state.value.copy(
                    isLoadingGenres = false,
                    genres = genres
                )
            }.onFailure { throwable ->
                _state.value = _state.value.copy(
                    isLoadingGenres = false,
                    errorMessage = throwable.message ?: "Failed to load genres"
                )
            }
        }
    }
}