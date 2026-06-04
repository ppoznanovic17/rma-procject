package rs.edu.raf.rma.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieDto(
    @SerialName("imdbId")
    val imdbId: String,
    val title: String,
    val year: Int? = null,
    val runtime: Int? = null,
    val imdbRating: Double? = null,
    val imdbVotes: Int? = null,
    val popularity: Double? = null,
    val posterPath: String? = null,
    val genres: List<GenreDto> = emptyList()
)