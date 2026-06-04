package rs.edu.raf.rma.data.remote.api

import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path
import rs.edu.raf.rma.data.remote.dto.MovieDto
import rs.edu.raf.rma.data.remote.dto.UserDto

interface ShowtimeApi {

    @GET("me")
    suspend fun getMe(): UserDto

    @GET("me/favorites")
    suspend fun getFavorites(): List<MovieDto>

    @POST("me/favorites/{movie_id}")
    suspend fun addFavorite(@Path("movie_id") movieId: String)

    @DELETE("me/favorites/{movie_id}")
    suspend fun removeFavorite(@Path("movie_id") movieId: String)

    @GET("me/watchlist")
    suspend fun getWatchlist(): List<MovieDto>

    @POST("me/watchlist/{movie_id}")
    suspend fun addWatchlist(@Path("movie_id") movieId: String)

    @DELETE("me/watchlist/{movie_id}")
    suspend fun removeWatchlist(@Path("movie_id") movieId: String)
}
