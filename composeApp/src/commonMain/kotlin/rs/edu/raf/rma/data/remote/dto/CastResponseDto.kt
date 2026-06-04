package rs.edu.raf.rma.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CastResponseDto(
    val page: Int = 1,
    val pageSize: Int = 10,
    val totalItems: Int = 0,
    val totalPages: Int = 0,
    val items: List<CastMemberDto> = emptyList()
)

@Serializable
data class CastMemberDto(
    val imdbId: String,
    val name: String,
    val professions: String? = null,
    val department: String? = null,
    val profilePath: String? = null
)
