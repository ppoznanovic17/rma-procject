package rs.edu.raf.rma.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import rs.edu.raf.rma.core.db.AppDatabase
import rs.edu.raf.rma.data.db.entity.CastMemberEntity
import rs.edu.raf.rma.data.db.entity.MovieUserFlagsEntity
import rs.edu.raf.rma.data.db.mapper.toCatalogBatch
import rs.edu.raf.rma.data.db.mapper.toDomain
import rs.edu.raf.rma.data.db.mapper.toEntity
import rs.edu.raf.rma.data.db.mapper.toFavoriteWatchlist
import rs.edu.raf.rma.data.db.mapper.toMovieEntity
import rs.edu.raf.rma.data.model.CastMember
import rs.edu.raf.rma.data.model.Genre
import rs.edu.raf.rma.data.model.ImageConfig
import rs.edu.raf.rma.data.model.Movie
import rs.edu.raf.rma.data.model.MovieDetail
import rs.edu.raf.rma.data.model.MovieFilters
import rs.edu.raf.rma.data.model.MovieVideo
import rs.edu.raf.rma.data.model.SortOption
import rs.edu.raf.rma.data.remote.api.MoviesApi
import rs.edu.raf.rma.data.remote.api.ShowtimeApi
import rs.edu.raf.rma.data.remote.mapper.toDomain
import rs.edu.raf.rma.data.remote.mapper.toImageConfig

class MoviesRepositoryImpl(
    private val appDatabase: AppDatabase,
    private val moviesApi: MoviesApi,
    private val showtimeApi: ShowtimeApi,
) : MoviesRepository {

    private val dao = appDatabase.movieDao()

    override fun observePagedCatalog(catalogKey: String): Flow<PagingData<Movie>> =
        Pager(
            config = PagingConfig(pageSize = PAGE_SIZE),
            pagingSourceFactory = {
                dao.pagingCatalogMovies(catalogKey)
            },
        ).flow.map { pagingData -> pagingData.map { it.toDomain() } }

    override fun observeMovieDetail(imdbId: String): Flow<MovieDetail?> =
        dao.observeMovieDetail(imdbId).map { it?.toDomain() }

    override fun observeCast(imdbId: String): Flow<List<CastMember>> =
        dao.observeCast(imdbId).map { rows -> rows.map { it.toDomain() } }

    override fun observeMovieFlags(imdbId: String): Flow<Pair<Boolean, Boolean>> =
        dao.observeUserFlags(imdbId).map { it.toFavoriteWatchlist() }

    override suspend fun refreshCatalog(
        catalogKey: String,
        sortOption: SortOption,
        filters: MovieFilters,
    ) {
        dao.deleteCatalogEntries(catalogKey)
        var currentPage = 1
        var hasNext = true
        while (hasNext) {
            val response = moviesApi.getMovies(
                page = currentPage,
                pageSize = PAGE_SIZE,
                sortBy = sortOption.apiValue,
                sortOrder = "desc",
                genreId = filters.selectedGenreId,
                query = filters.query.takeIf { it.isNotBlank() },
                minYear = filters.minYear,
                maxYear = filters.maxYear,
                minRating = filters.minRating,
            )
            val startPosition = (currentPage - 1) * PAGE_SIZE
            val (movies, entries) = response.items.toCatalogBatch(catalogKey, startPosition)
            dao.replaceCatalogPage(
                catalogKey = catalogKey,
                entries = entries,
                movies = movies,
            )
            hasNext = currentPage < response.totalPages
            currentPage++
        }
    }

    override suspend fun refreshMovieDetail(imdbId: String) {
        val detailDto = moviesApi.getMovieDetail(imdbId)
        val castDto = moviesApi.getMovieCast(imdbId, pageSize = 50)
        dao.upsertDetail(detailDto.toEntity())
        dao.upsertMovie(detailDto.toMovieEntity())
        dao.deleteCastForMovie(imdbId)
        dao.insertCast(
            castDto.items.mapIndexed { index, member ->
                CastMemberEntity(
                    movieImdbId = imdbId,
                    castImdbId = member.imdbId,
                    name = member.name,
                    department = member.department,
                    profilePath = member.profilePath,
                    position = index,
                )
            },
        )
    }

    override suspend fun getGenres(): List<Genre> =
        moviesApi.getGenres().map { it.toDomain() }

    override suspend fun getImageConfig(): ImageConfig =
        moviesApi.getConfig().toImageConfig()

    override suspend fun getMovieBackdropPaths(imdbId: String): List<String> =
        moviesApi.getMovieImages(imdbId, "backdrop").backdrops.map { it.filePath }

    override suspend fun getMovieTrailers(imdbId: String): List<MovieVideo> =
        moviesApi.getMovieVideos(imdbId, "Trailer").map { it.toDomain() }

    override suspend fun setFavorite(imdbId: String, enabled: Boolean): Result<Unit> {
        val previous = dao.observeUserFlags(imdbId).first()
        val now = System.currentTimeMillis()
        dao.upsertUserFlags(
            MovieUserFlagsEntity(
                imdbId = imdbId,
                isFavorite = enabled,
                isWatchlist = previous?.isWatchlist == true,
                favoriteAddedAt = if (enabled) now else 0L,
                watchlistAddedAt = previous?.watchlistAddedAt ?: 0L,
            ),
        )
        return runCatching {
            if (enabled) showtimeApi.addFavorite(imdbId) else showtimeApi.removeFavorite(imdbId)
        }.onFailure {
            dao.upsertUserFlags(previous ?: MovieUserFlagsEntity(imdbId = imdbId))
        }
    }

    override suspend fun setWatchlist(imdbId: String, enabled: Boolean): Result<Unit> {
        val previous = dao.observeUserFlags(imdbId).first()
        val now = System.currentTimeMillis()
        dao.upsertUserFlags(
            MovieUserFlagsEntity(
                imdbId = imdbId,
                isFavorite = previous?.isFavorite == true,
                isWatchlist = enabled,
                favoriteAddedAt = previous?.favoriteAddedAt ?: 0L,
                watchlistAddedAt = if (enabled) now else 0L,
            ),
        )
        return runCatching {
            if (enabled) showtimeApi.addWatchlist(imdbId) else showtimeApi.removeWatchlist(imdbId)
        }.onFailure {
            dao.upsertUserFlags(previous ?: MovieUserFlagsEntity(imdbId = imdbId))
        }
    }

    companion object {
        const val PAGE_SIZE = 20
    }
}
