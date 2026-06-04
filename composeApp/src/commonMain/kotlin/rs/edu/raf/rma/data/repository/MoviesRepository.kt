package rs.edu.raf.rma.data.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import rs.edu.raf.rma.data.model.CastMember
import rs.edu.raf.rma.data.model.Genre
import rs.edu.raf.rma.data.model.ImageConfig
import rs.edu.raf.rma.data.model.Movie
import rs.edu.raf.rma.data.model.MovieDetail
import rs.edu.raf.rma.data.model.MovieFilters
import rs.edu.raf.rma.data.model.MovieVideo
import rs.edu.raf.rma.data.model.SortOption

interface MoviesRepository {
    fun observePagedCatalog(catalogKey: String): Flow<PagingData<Movie>>
    fun observeMovieDetail(imdbId: String): Flow<MovieDetail?>
    fun observeCast(imdbId: String): Flow<List<CastMember>>
    fun observeMovieFlags(imdbId: String): Flow<Pair<Boolean, Boolean>>
    suspend fun refreshCatalog(
        catalogKey: String,
        sortOption: SortOption,
        filters: MovieFilters,
    )
    suspend fun refreshMovieDetail(imdbId: String)
    suspend fun getGenres(): List<Genre>
    suspend fun getImageConfig(): ImageConfig
    suspend fun getMovieBackdropPaths(imdbId: String): List<String>
    suspend fun getMovieTrailers(imdbId: String): List<MovieVideo>
    suspend fun setFavorite(imdbId: String, enabled: Boolean): Result<Unit>
    suspend fun setWatchlist(imdbId: String, enabled: Boolean): Result<Unit>
}
