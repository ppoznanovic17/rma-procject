package rs.edu.raf.rma.data.model

fun catalogKey(sortOption: SortOption, filters: MovieFilters): String {
    return listOf(
        sortOption.apiValue,
        filters.query,
        filters.selectedGenreId?.toString().orEmpty(),
        filters.minYear?.toString().orEmpty(),
        filters.maxYear?.toString().orEmpty(),
        filters.minRating?.toString().orEmpty(),
    ).joinToString("|")
}
