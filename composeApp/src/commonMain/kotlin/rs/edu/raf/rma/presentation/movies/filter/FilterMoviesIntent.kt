package rs.edu.raf.rma.presentation.movies.filter

import rs.edu.raf.rma.data.model.MovieFilters

sealed interface FilterMoviesIntent {
    data object LoadGenres : FilterMoviesIntent
    data class ApplyFilters(val filters: MovieFilters) : FilterMoviesIntent
    data object ClearAll : FilterMoviesIntent
}