package rs.edu.raf.rma.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MovieVideoDto(
    val key: String,
    val site: String? = null,
    val name: String? = null,
    val type: String? = null,
    val official: Boolean? = null,
    val publishedAt: String? = null
)
