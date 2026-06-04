package rs.edu.raf.rma.data.model

data class MovieDetail(
    val imdbId: String,
    val title: String,
    val overview: String?,
    val year: Int?,
    val runtime: Int?,
    val budget: Long?,
    val revenue: Long?,
    val languageCode: String?,
    val popularity: Double?,
    val imdbRating: Double?,
    val imdbVotes: Int?,
    val tmdbRating: Double?,
    val tmdbVotes: Int?,
    val posterPath: String?,
    val backdropPath: String?,
    val genres: List<Genre>
)

data class CastMember(
    val imdbId: String,
    val name: String,
    val department: String?,
    val profilePath: String?
)

data class MovieVideo(
    val key: String,
    val site: String?,
    val name: String?
)
