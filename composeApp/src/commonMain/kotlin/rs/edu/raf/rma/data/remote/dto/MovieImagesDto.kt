package rs.edu.raf.rma.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MovieImagesResponseDto(
    val backdrops: List<BackdropDto> = emptyList()
)

@Serializable
data class BackdropDto(
    val filePath: String,
    val width: Int? = null,
    val height: Int? = null,
    val voteAverage: Double? = null,
    val language: String? = null
)
