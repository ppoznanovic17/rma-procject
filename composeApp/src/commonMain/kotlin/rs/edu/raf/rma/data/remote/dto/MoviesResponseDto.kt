package rs.edu.raf.rma.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MoviesResponseDto(
    val page: Int = 1,
    val pageSize: Int = 30,
    val totalItems: Int = 0,
    val totalPages: Int = 0,
    val items: List<MovieDto> = emptyList()
)