package rs.edu.raf.rma.presentation.movies.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import rs.edu.raf.rma.presentation.common.TmdbImageRole
import rs.edu.raf.rma.presentation.common.rememberTmdbImageUrl
import rs.edu.raf.rma.data.model.CastMember
import rs.edu.raf.rma.data.model.MovieDetail
import kotlin.math.round

private val Bg = Color(0xFF000000)
private val CardBg = Color(0xFF1A1A1A)
private val Muted = Color(0xFF8B95A5)
private val AccentRed = Color(0xFFE53935)
private val StarYellow = Color(0xFFFFC400)
private val TmdbBlue = Color(0xFF01B4E4)
private val GenreRed = Color(0xFFE53935)

@Composable
fun MovieDetailsScreen(
    viewModel: MovieDetailsViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val uriHandler = LocalUriHandler.current

    when {
        state.isLoading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Bg),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AccentRed)
            }
        }

        state.errorMessage != null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Bg)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.errorMessage ?: "Error",
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.onRetry() },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
                ) {
                    Text("Retry")
                }
            }
        }

        state.detail != null -> {
            val detail = state.detail!!
            val heroPath = detail.backdropPath
                ?: state.backdropPaths.firstOrNull()
                ?: detail.posterPath

            MovieDetailsContent(
                detail = detail,
                heroBackdropPath = heroPath,
                backdropPaths = state.backdropPaths,
                actors = state.actors,
                firstTrailerKey = state.firstTrailer?.key,
                isFavorite = state.isFavorite,
                isWatchlist = state.isWatchlist,
                onBack = onBack,
                onToggleFavorite = { viewModel.toggleFavorite() },
                onToggleWatchlist = { viewModel.toggleWatchlist() },
                onPlayTrailer = { key ->
                    uriHandler.openUri("https://www.youtube.com/watch?v=$key")
                }
            )
        }
    }
}

@Composable
private fun MovieDetailsContent(
    detail: MovieDetail,
    heroBackdropPath: String?,
    backdropPaths: List<String>,
    actors: List<CastMember>,
    firstTrailerKey: String?,
    isFavorite: Boolean,
    isWatchlist: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onPlayTrailer: (String) -> Unit,
) {
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(scroll)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            val backdropUrl = rememberTmdbImageUrl(heroBackdropPath, TmdbImageRole.Backdrop)
            if (backdropUrl != null) {
                AsyncImage(
                    model = backdropUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CardBg)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.1f),
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            )

            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .padding(8.dp)
                    .align(Alignment.TopStart)
                    .background(Color.Black.copy(alpha = 0.45f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            if (firstTrailerKey != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(AccentRed)
                        .clickable { onPlayTrailer(firstTrailerKey) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play trailer",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .offset(y = (-40).dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val posterUrl = rememberTmdbImageUrl(detail.posterPath, TmdbImageRole.Poster)
            Box(
                modifier = Modifier
                    .width(110.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardBg)
            ) {
                if (posterUrl != null) {
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = detail.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 44.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = detail.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                val year = detail.year?.toString() ?: "—"
                val runtime = detail.runtime?.let { "$it min" } ?: "—"
                Text(
                    text = "$year • $runtime",
                    color = Muted,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "★", color = StarYellow, fontSize = 18.sp)
                val imdb = detail.imdbRating?.let { formatOneDecimal(it) } ?: "—"
                Text(
                    text = "$imdb /10",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Text(
                    text = formatVoteCount(detail.imdbVotes),
                    color = Muted,
                    fontSize = 13.sp
                )
            }
            val tmdb = detail.tmdbRating?.let { formatOneDecimal(it) } ?: "—"
            Text(
                text = "TMDB $tmdb",
                color = TmdbBlue,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = onToggleFavorite,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFavorite) AccentRed else CardBg,
                ),
                modifier = Modifier.weight(1f),
            ) {
                Text(if (isFavorite) "★ Favorite" else "☆ Favorite")
            }
            Button(
                onClick = onToggleWatchlist,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isWatchlist) TmdbBlue else CardBg,
                ),
                modifier = Modifier.weight(1f),
            ) {
                Text(if (isWatchlist) "✓ Watchlist" else "+ Watchlist")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        FlowGenreRow(
            genres = detail.genres.map { it.name },
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        SectionTitle("OVERVIEW")
        Text(
            text = detail.overview.orEmpty(),
            color = Color.White,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        SectionTitle("INFO")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoCard("Budget", formatMoneyUsd(detail.budget))
            InfoCard("Revenue", formatMoneyUsd(detail.revenue))
            InfoCard(
                "Language",
                detail.languageCode?.uppercase() ?: "—"
            )
            InfoCard(
                "Popularity",
                detail.popularity?.let { formatOneDecimal(it) } ?: "—"
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionTitle("IMAGES")
        val imageRowScroll = rememberScrollState()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(imageRowScroll)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val paths = if (backdropPaths.isNotEmpty()) backdropPaths else listOfNotNull(detail.backdropPath)
            paths.distinct().forEach { path ->
                BackdropStripItem(path = path)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionTitle("ACTORS")
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            actors.forEach { actor ->
                ActorRow(actor)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun FlowGenreRow(genres: List<String>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        genres.forEach { name ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = GenreRed
            ) {
                Text(
                    text = name,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoCard(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardBg,
        modifier = Modifier.widthIn(min = 96.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = label, color = Muted, fontSize = 11.sp)
            Text(
                text = value,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun ActorRow(actor: CastMember) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val profileUrl = rememberTmdbImageUrl(actor.profilePath, TmdbImageRole.Profile)
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(CardBg)
        ) {
            if (profileUrl != null) {
                AsyncImage(
                    model = profileUrl,
                    contentDescription = actor.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        Text(
            text = actor.name,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun BackdropStripItem(path: String) {
    val url = rememberTmdbImageUrl(path, TmdbImageRole.Backdrop)
    if (url != null) {
        AsyncImage(
            model = url,
            contentDescription = null,
            modifier = Modifier
                .width(220.dp)
                .height(124.dp)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )
    }
}

private fun formatOneDecimal(value: Double): String {
    val r = round(value * 10) / 10
    return if (r % 1.0 == 0.0) r.toInt().toString() else r.toString()
}

private fun formatVoteCount(votes: Int?): String {
    if (votes == null || votes <= 0) return "— votes"
    return when {
        votes >= 1_000_000 -> {
            val value = round(votes / 1_000_000.0 * 10) / 10
            if (value % 1.0 == 0.0) "${value.toInt()}M votes" else "${value}M votes"
        }

        votes >= 1_000 -> "${votes / 1_000}K votes"
        else -> "$votes votes"
    }
}

private fun formatMoneyUsd(amount: Long?): String {
    if (amount == null || amount <= 0L) return "—"
    val millions = amount / 1_000_000.0
    return if (millions >= 1.0) {
        val r = round(millions * 10) / 10
        if (r % 1.0 == 0.0) "$${r.toInt()}M" else "$${r}M"
    } else {
        "$${amount / 1000}K"
    }
}
