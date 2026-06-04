package rs.edu.raf.rma.presentation.movies.list

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import rs.edu.raf.rma.data.model.Movie
import rs.edu.raf.rma.data.model.MovieFilters
import rs.edu.raf.rma.data.model.SortOption

interface MoviesListContract {
    data class UiState(
        val pagedMovies: Flow<PagingData<Movie>>,
        val sortOption: SortOption = SortOption.RATING,
        val filters: MovieFilters = MovieFilters(),
        val isRefreshing: Boolean = false,
        val error: Throwable? = null,
    ) {
        val activeFiltersCount: Int
            get() {
                var count = 0
                if (filters.query.isNotBlank()) count++
                if (filters.selectedGenreId != null) count++
                if (filters.minYear != null) count++
                if (filters.maxYear != null) count++
                if (filters.minRating != null) count++
                return count
            }
    }

    sealed class UiEvent {
        data object Refresh : UiEvent()
        data class ChangeSort(val sortOption: SortOption) : UiEvent()
    }

    sealed class SideEffect
}
