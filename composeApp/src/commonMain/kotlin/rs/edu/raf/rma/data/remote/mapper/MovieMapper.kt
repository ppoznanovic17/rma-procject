package rs.edu.raf.rma.data.remote.mapper

import rs.edu.raf.rma.data.remote.dto.MovieDto
import rs.edu.raf.rma.data.model.Movie

fun MovieDto.toDomain(): Movie {
    return Movie(
        id = imdbId,
        title = title,
        year = year,
        runtime = runtime,
        imdbRating = imdbRating,
        imdbVotes = imdbVotes,
        popularity = popularity,
        posterPath = posterPath,
        genres = genres.map { it.toDomain() }
    )
}