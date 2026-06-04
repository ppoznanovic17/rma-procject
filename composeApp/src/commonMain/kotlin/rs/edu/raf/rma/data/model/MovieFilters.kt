package rs.edu.raf.rma.data.model

data class MovieFilters(
    val query: String = "",
    val selectedGenreId: Int? = null,
    val minYear: Int? = null,
    val maxYear: Int? = null,
    val minRating: Double? = null
)