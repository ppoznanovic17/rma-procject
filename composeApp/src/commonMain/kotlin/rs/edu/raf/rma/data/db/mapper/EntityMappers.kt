package rs.edu.raf.rma.data.db.mapper

import rs.edu.raf.rma.data.db.entity.CatalogEntryEntity
import rs.edu.raf.rma.data.db.entity.CastMemberEntity
import rs.edu.raf.rma.data.db.entity.MovieDetailEntity
import rs.edu.raf.rma.data.db.entity.MovieEntity
import rs.edu.raf.rma.data.db.entity.MovieUserFlagsEntity
import rs.edu.raf.rma.data.db.entity.QuizStatsEntity
import rs.edu.raf.rma.data.db.entity.UserProfileEntity
import rs.edu.raf.rma.data.model.Genre
import rs.edu.raf.rma.data.model.Movie
import rs.edu.raf.rma.data.model.MovieDetail
import rs.edu.raf.rma.data.model.CastMember
import rs.edu.raf.rma.data.remote.dto.MovieDetailDto
import rs.edu.raf.rma.data.remote.dto.MovieDto
import rs.edu.raf.rma.data.remote.dto.UserDto

fun MovieDto.toEntity(): MovieEntity = MovieEntity(
    imdbId = imdbId,
    title = title,
    year = year,
    imdbRating = imdbRating,
    imdbVotes = imdbVotes,
    posterPath = posterPath,
    genreNames = genres.joinToString("|") { it.name },
)

fun MovieEntity.toDomain(): Movie = Movie(
    id = imdbId,
    title = title,
    year = year,
    runtime = null,
    imdbRating = imdbRating,
    imdbVotes = imdbVotes,
    popularity = null,
    posterPath = posterPath,
    genres = genreNames.split("|").filter { it.isNotBlank() }.map { Genre(id = 0, name = it) },
)

fun MovieDetailDto.toMovieEntity(): MovieEntity = MovieEntity(
    imdbId = imdbId,
    title = title,
    year = year,
    imdbRating = imdbRating,
    imdbVotes = imdbVotes,
    posterPath = posterPath,
    genreNames = genres.joinToString("|") { it.name },
)

fun MovieDetailDto.toEntity(): MovieDetailEntity = MovieDetailEntity(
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
    genreNames = genres.joinToString("|") { it.name },
)

fun MovieDetailEntity.toDomain(): MovieDetail = MovieDetail(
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
    genres = genreNames.split("|").filter { it.isNotBlank() }.map { Genre(id = 0, name = it) },
)

fun CastMemberEntity.toDomain(): CastMember = CastMember(
    imdbId = castImdbId,
    name = name,
    department = department,
    profilePath = profilePath,
)

fun UserDto.toEntity(): UserProfileEntity = UserProfileEntity(
    userId = id,
    username = username,
    fullName = fullName,
)

fun List<MovieDto>.toCatalogBatch(
    catalogKey: String,
    startPosition: Int,
): Pair<List<MovieEntity>, List<CatalogEntryEntity>> {
    val movies = map { it.toEntity() }
    val entries = mapIndexed { index, dto ->
        CatalogEntryEntity(
            catalogKey = catalogKey,
            imdbId = dto.imdbId,
            position = startPosition + index,
        )
    }
    return movies to entries
}

fun MovieUserFlagsEntity?.toFavoriteWatchlist(): Pair<Boolean, Boolean> {
    return (this?.isFavorite == true) to (this?.isWatchlist == true)
}

fun defaultQuizStats(): QuizStatsEntity = QuizStatsEntity()
