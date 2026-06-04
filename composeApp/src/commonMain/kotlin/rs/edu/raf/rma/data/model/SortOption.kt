package rs.edu.raf.rma.data.model

enum class SortOption(
    val apiValue: String,
    val displayName: String
) {
    RATING("imdb_rating", "Rating"),
    YEAR("year", "Year"),
    TITLE("title", "Title"),
    POPULARITY("popularity", "Popularity")
}