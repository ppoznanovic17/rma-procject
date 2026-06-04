package rs.edu.raf.rma.data.remote.mapper

import rs.edu.raf.rma.data.remote.dto.CastMemberDto
import rs.edu.raf.rma.data.remote.dto.MovieDetailDto
import rs.edu.raf.rma.data.remote.dto.MovieVideoDto
import rs.edu.raf.rma.data.model.CastMember
import rs.edu.raf.rma.data.model.MovieDetail
import rs.edu.raf.rma.data.model.MovieVideo

fun MovieDetailDto.toDomain(): MovieDetail {
    return MovieDetail(
        imdbId = imdbId,
        title = title,
        overview = overview,
        year = year,
        runtime = runtime,
        budget = budget,
        revenue = revenue,
        languageCode = languageCode,
        popularity = popularity,
        imdbRating = imdbRating,
        imdbVotes = imdbVotes,
        tmdbRating = tmdbRating,
        tmdbVotes = tmdbVotes,
        posterPath = posterPath,
        backdropPath = backdropPath,
        genres = genres.map { it.toDomain() }
    )
}

fun CastMemberDto.toDomain(): CastMember {
    return CastMember(
        imdbId = imdbId,
        name = name,
        department = department,
        profilePath = profilePath
    )
}

fun MovieVideoDto.toDomain(): MovieVideo {
    return MovieVideo(
        key = key,
        site = site,
        name = name
    )
}
