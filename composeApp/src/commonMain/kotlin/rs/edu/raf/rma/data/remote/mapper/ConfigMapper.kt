package rs.edu.raf.rma.data.remote.mapper

import rs.edu.raf.rma.data.remote.dto.ConfigEntryDto
import rs.edu.raf.rma.data.model.ImageConfig

fun List<ConfigEntryDto>.toImageConfig(): ImageConfig {
    val map = associate { it.key to it.value }
    val rawBase = map["image_base_url"]?.trim()?.removeSuffix("/")
        ?: "https://image.tmdb.org/t/p"
    val imageBaseUrl = "$rawBase/"

    fun splitSizes(key: String): List<String> =
        map[key]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()

    val posterSizes = splitSizes("poster_sizes")
    val backdropSizes = splitSizes("backdrop_sizes")
    val profileSizes = splitSizes("profile_sizes")
    val logoSizes = splitSizes("logo_sizes")

    fun pick(preferred: String, sizes: List<String>, fallback: String): String =
        when {
            sizes.contains(preferred) -> preferred
            sizes.isNotEmpty() -> sizes.firstOrNull { it != "original" } ?: sizes.last()
            else -> fallback
        }

    return ImageConfig(
        imageBaseUrl = imageBaseUrl,
        posterSize = pick("w342", posterSizes, "w342"),
        backdropSize = pick("w780", backdropSizes, "w780"),
        profileSize = pick("w185", profileSizes, "w185"),
        logoSize = pick("w300", logoSizes, "w300")
    )
}
