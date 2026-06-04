package rs.edu.raf.rma.data.model

data class Movie(
    val id: String,
    val title: String,
    val year: Int?,
    val runtime: Int?,
    val imdbRating: Double?,
    val imdbVotes: Int?,
    val popularity: Double?,
    val posterPath: String?,
    val genres: List<Genre>
)