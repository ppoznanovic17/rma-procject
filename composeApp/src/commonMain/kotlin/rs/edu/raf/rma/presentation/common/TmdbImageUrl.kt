package rs.edu.raf.rma.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import org.koin.compose.koinInject
import rs.edu.raf.rma.data.model.ImageConfig
import rs.edu.raf.rma.presentation.store.ImageConfigStore

private fun fallbackImageConfig() = ImageConfig(
    imageBaseUrl = "https://image.tmdb.org/t/p/",
    posterSize = "w342",
    backdropSize = "w780",
    profileSize = "w185",
    logoSize = "w300"
)

enum class TmdbImageRole {
    Poster,
    Backdrop,
    Profile,
    Logo
}

fun buildTmdbImageUrl(
    config: ImageConfig,
    path: String?,
    role: TmdbImageRole
): String? {
    if (path.isNullOrBlank()) return null
    val normalized = if (path.startsWith("/")) path else "/$path"
    val size = when (role) {
        TmdbImageRole.Poster -> config.posterSize
        TmdbImageRole.Backdrop -> config.backdropSize
        TmdbImageRole.Profile -> config.profileSize
        TmdbImageRole.Logo -> config.logoSize
    }
    return "${config.imageBaseUrl}$size$normalized"
}

@Composable
fun rememberTmdbImageUrl(path: String?, role: TmdbImageRole): String? {
    val store: ImageConfigStore = koinInject()
    val cfg by store.config.collectAsState()
    return remember(path, cfg, role) {
        buildTmdbImageUrl(cfg ?: fallbackImageConfig(), path, role)
    }
}
