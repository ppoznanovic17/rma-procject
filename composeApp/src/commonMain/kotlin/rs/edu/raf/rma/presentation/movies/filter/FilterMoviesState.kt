package rs.edu.raf.rma.presentation.movies.filter

import rs.edu.raf.rma.data.model.Genre

data class FilterMoviesState(
    val query: String = "",
    val selectedGenreId: Int? = null,
    val minYear: Int? = null,
    val maxYear: Int? = null,
    val minRating: Float = 0f,
    val genres: List<Genre> = emptyList(),
    val isLoadingGenres: Boolean = false,
    val errorMessage: String? = null
)