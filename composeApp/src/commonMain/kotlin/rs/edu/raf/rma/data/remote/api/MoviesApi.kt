package rs.edu.raf.rma.data.remote.api

import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query
import rs.edu.raf.rma.data.remote.dto.CastResponseDto
import rs.edu.raf.rma.data.remote.dto.ConfigEntryDto
import rs.edu.raf.rma.data.remote.dto.GenreDto
import rs.edu.raf.rma.data.remote.dto.MovieDetailDto
import rs.edu.raf.rma.data.remote.dto.MovieImagesResponseDto
import rs.edu.raf.rma.data.remote.dto.MovieVideoDto
import rs.edu.raf.rma.data.remote.dto.MoviesResponseDto

interface MoviesApi {

    @GET("movies")
    suspend fun getMovies(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 30,
        @Query("sort_by") sortBy: String = "imdb_rating",
        @Query("sort_order") sortOrder: String = "desc",
        @Query("genre_id") genreId: Int? = null,
        @Query("query") query: String? = null,
        @Query("min_year") minYear: Int? = null,
        @Query("max_year") maxYear: Int? = null,
        @Query("min_rating") minRating: Double? = null
    ): MoviesResponseDto

    @GET("genres")
    suspend fun getGenres(): List<GenreDto>

    @GET("config")
    suspend fun getConfig(): List<ConfigEntryDto>

    @GET("movies/{id}")
    suspend fun getMovieDetail(@Path("id") id: String): MovieDetailDto

    @GET("movies/{id}/cast")
    suspend fun getMovieCast(
        @Path("id") id: String,
        @Query("page_size") pageSize: Int = 10
    ): CastResponseDto

    @GET("movies/{id}/images")
    suspend fun getMovieImages(
        @Path("id") id: String,
        @Query("type") type: String = "backdrop"
    ): MovieImagesResponseDto

    @GET("movies/{id}/videos")
    suspend fun getMovieVideos(
        @Path("id") id: String,
        @Query("type") type: String = "Trailer"
    ): List<MovieVideoDto>
}