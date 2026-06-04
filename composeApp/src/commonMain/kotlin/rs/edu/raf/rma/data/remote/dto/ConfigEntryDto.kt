package rs.edu.raf.rma.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ConfigEntryDto(
    val key: String,
    val value: String
)
