package rs.edu.raf.rma.data.repository

import kotlinx.coroutines.flow.Flow
import rs.edu.raf.rma.data.model.Movie

data class UserProfile(
    val userId: Int,
    val username: String,
    val fullName: String,
)

interface UserDataRepository {
    fun observeProfile(): Flow<UserProfile?>
    fun observeFavoriteCount(): Flow<Int>
    fun observeWatchlistCount(): Flow<Int>
    fun observeFavorites(): Flow<List<Movie>>
    fun observeWatchlist(): Flow<List<Movie>>
    suspend fun refreshProfile()
    suspend fun refreshFavorites()
    suspend fun refreshWatchlist()
    suspend fun clearUserLocalData()
}
