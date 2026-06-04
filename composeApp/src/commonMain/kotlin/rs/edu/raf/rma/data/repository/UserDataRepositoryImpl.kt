package rs.edu.raf.rma.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import rs.edu.raf.rma.core.db.AppDatabase
import rs.edu.raf.rma.data.db.mapper.defaultQuizStats
import rs.edu.raf.rma.data.db.mapper.toDomain
import rs.edu.raf.rma.data.db.mapper.toEntity
import rs.edu.raf.rma.data.model.Movie
import rs.edu.raf.rma.data.remote.api.ShowtimeApi

class UserDataRepositoryImpl(
    private val appDatabase: AppDatabase,
    private val showtimeApi: ShowtimeApi,
) : UserDataRepository {

    private val dao = appDatabase.movieDao()

    override fun observeProfile(): Flow<UserProfile?> =
        dao.observeUserProfile().map { entity ->
            entity?.let {
                UserProfile(
                    userId = it.userId,
                    username = it.username,
                    fullName = it.fullName,
                )
            }
        }

    override fun observeFavoriteCount(): Flow<Int> =
        dao.observeFavoriteCount().distinctUntilChanged()

    override fun observeWatchlistCount(): Flow<Int> =
        dao.observeWatchlistCount().distinctUntilChanged()

    override fun observeFavorites(): Flow<List<Movie>> =
        dao.observeFavoriteMovies()
            .distinctUntilChanged()
            .map { rows -> rows.map { it.toDomain() } }

    override fun observeWatchlist(): Flow<List<Movie>> =
        dao.observeWatchlistMovies()
            .distinctUntilChanged()
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun refreshProfile() {
        val user = showtimeApi.getMe()
        dao.upsertUserProfile(user.toEntity())
    }

    override suspend fun refreshFavorites() {
        val movies = showtimeApi.getFavorites()
        val now = System.currentTimeMillis()
        movies.forEachIndexed { index, dto ->
            dao.upsertMovie(dto.toEntity())
            dao.upsertUserFlags(
                rs.edu.raf.rma.data.db.entity.MovieUserFlagsEntity(
                    imdbId = dto.imdbId,
                    isFavorite = true,
                    isWatchlist = false,
                    favoriteAddedAt = now - index,
                    watchlistAddedAt = 0L,
                ),
            )
        }
    }

    override suspend fun refreshWatchlist() {
        val movies = showtimeApi.getWatchlist()
        val now = System.currentTimeMillis()
        movies.forEachIndexed { index, dto ->
            dao.upsertMovie(dto.toEntity())
            val existing = dao.observeUserFlags(dto.imdbId).first()
            dao.upsertUserFlags(
                rs.edu.raf.rma.data.db.entity.MovieUserFlagsEntity(
                    imdbId = dto.imdbId,
                    isFavorite = existing?.isFavorite == true,
                    isWatchlist = true,
                    favoriteAddedAt = existing?.favoriteAddedAt ?: 0L,
                    watchlistAddedAt = now - index,
                ),
            )
        }
    }

    override suspend fun clearUserLocalData() {
        dao.clearUserFlags()
        dao.clearUserProfile()
        dao.upsertQuizStats(defaultQuizStats())
    }
}
