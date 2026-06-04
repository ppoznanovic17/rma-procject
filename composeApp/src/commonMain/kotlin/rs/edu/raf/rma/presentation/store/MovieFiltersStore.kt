package rs.edu.raf.rma.presentation.store

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import rs.edu.raf.rma.data.model.MovieFilters


class MovieFiltersStore {
    private val _filters = MutableStateFlow(MovieFilters())
    val filters: StateFlow<MovieFilters> = _filters.asStateFlow()

    fun apply(filters: MovieFilters) {
        _filters.value = filters
    }
}
