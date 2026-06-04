package rs.edu.raf.rma.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val imdbId: String,
    val title: String,
    val year: Int?,
    val imdbRating: Double?,
    val imdbVotes: Int?,
    val posterPath: String?,
    val genreNames: String,
)

@Entity(tableName = "catalog_entries")
data class CatalogEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val catalogKey: String,
    val imdbId: String,
    val position: Int,
)

@Entity(tableName = "movie_details")
data class MovieDetailEntity(
    @PrimaryKey val imdbId: String,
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
    val genreNames: String,
)

@Entity(tableName = "cast_members")
data class CastMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val movieImdbId: String,
    val castImdbId: String,
    val name: String,
    val department: String?,
    val profilePath: String?,
    val position: Int,
)

@Entity(tableName = "movie_user_flags")
data class MovieUserFlagsEntity(
    @PrimaryKey val imdbId: String,
    val isFavorite: Boolean = false,
    val isWatchlist: Boolean = false,
    val favoriteAddedAt: Long = 0L,
    val watchlistAddedAt: Long = 0L,
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val userId: Int,
    val username: String,
    val fullName: String,
)

@Entity(tableName = "quiz_stats")
data class QuizStatsEntity(
    @PrimaryKey val id: Int = 1,
    val bestScore: Double = 0.0,
    val quizzesPlayed: Int = 0,
)
