package rs.edu.raf.rma.data.db.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import rs.edu.raf.rma.data.db.entity.CatalogEntryEntity
import rs.edu.raf.rma.data.db.entity.CastMemberEntity
import rs.edu.raf.rma.data.db.entity.MovieDetailEntity
import rs.edu.raf.rma.data.db.entity.MovieEntity
import rs.edu.raf.rma.data.db.entity.MovieUserFlagsEntity
import rs.edu.raf.rma.data.db.entity.QuizStatsEntity
import rs.edu.raf.rma.data.db.entity.UserProfileEntity
@Dao
interface MovieDao {

    @Upsert
    suspend fun upsertMovies(movies: List<MovieEntity>)

    @Upsert
    suspend fun upsertMovie(movie: MovieEntity)

    @Upsert
    suspend fun upsertDetail(detail: MovieDetailEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCast(members: List<CastMemberEntity>)

    @Query("DELETE FROM cast_members WHERE movieImdbId = :imdbId")
    suspend fun deleteCastForMovie(imdbId: String)

    @Query("DELETE FROM catalog_entries WHERE catalogKey = :catalogKey")
    suspend fun deleteCatalogEntries(catalogKey: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCatalogEntries(entries: List<CatalogEntryEntity>)

    @Transaction
    @Query(
        """
        SELECT m.* FROM movies m
        INNER JOIN catalog_entries c ON c.imdbId = m.imdbId
        WHERE c.catalogKey = :catalogKey
        ORDER BY c.position ASC
        """,
    )
    fun pagingCatalogMovies(catalogKey: String): PagingSource<Int, MovieEntity>

    @Query("SELECT * FROM movie_details WHERE imdbId = :imdbId LIMIT 1")
    fun observeMovieDetail(imdbId: String): Flow<MovieDetailEntity?>

    @Query("SELECT * FROM cast_members WHERE movieImdbId = :imdbId ORDER BY position ASC")
    fun observeCast(imdbId: String): Flow<List<CastMemberEntity>>

    @Upsert
    suspend fun upsertUserFlags(flags: MovieUserFlagsEntity)

    @Query("SELECT * FROM movie_user_flags WHERE imdbId = :imdbId LIMIT 1")
    fun observeUserFlags(imdbId: String): Flow<MovieUserFlagsEntity?>

    @Query(
        """
        SELECT m.* FROM movies m
        INNER JOIN movie_user_flags f ON f.imdbId = m.imdbId
        WHERE f.isFavorite = 1
        ORDER BY f.favoriteAddedAt DESC
        """,
    )
    fun observeFavoriteMovies(): Flow<List<MovieEntity>>

    @Query(
        """
        SELECT m.* FROM movies m
        INNER JOIN movie_user_flags f ON f.imdbId = m.imdbId
        WHERE f.isWatchlist = 1
        ORDER BY f.watchlistAddedAt DESC
        """,
    )
    fun observeWatchlistMovies(): Flow<List<MovieEntity>>

    @Query("SELECT COUNT(*) FROM movie_user_flags WHERE isFavorite = 1")
    fun observeFavoriteCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM movie_user_flags WHERE isWatchlist = 1")
    fun observeWatchlistCount(): Flow<Int>

    @Query("DELETE FROM movie_user_flags")
    suspend fun clearUserFlags()

    @Upsert
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Query("DELETE FROM user_profile")
    suspend fun clearUserProfile()

    @Upsert
    suspend fun upsertQuizStats(stats: QuizStatsEntity)

    @Query("SELECT * FROM quiz_stats WHERE id = 1 LIMIT 1")
    fun observeQuizStats(): Flow<QuizStatsEntity?>

    @Transaction
    suspend fun replaceCatalogPage(
        catalogKey: String,
        entries: List<CatalogEntryEntity>,
        movies: List<MovieEntity>,
    ) {
        upsertMovies(movies)
        insertCatalogEntries(entries)
    }
}
