package rs.edu.raf.rma.presentation.movies.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import rs.edu.raf.rma.data.model.Movie
import rs.edu.raf.rma.presentation.common.TmdbImageRole
import rs.edu.raf.rma.presentation.common.rememberTmdbImageUrl
import kotlin.math.round

private val CardBg = Color(0xFF1A2332)
private val Muted = Color(0xFF8B95A5)
private val StarYellow = Color(0xFFFFC400)
private val GenreChip = Color(0xFF2A3444)

@Composable
fun PremiereMovieCard(
    movie: Movie,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardBg,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val posterUrl = rememberTmdbImageUrl(movie.posterPath, TmdbImageRole.Poster)
            Box(
                modifier = Modifier
                    .width(116.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GenreChip),
            ) {
                if (posterUrl != null) {
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = movie.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(movie.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text(movie.year?.toString() ?: "—", color = Muted, fontSize = 15.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("★", color = StarYellow, fontSize = 17.sp)
                    Text(
                        movie.imdbRating?.let { ((it * 10).toInt() / 10.0).toString() } ?: "—",
                        color = StarYellow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                    )
                    Text(formatVoteCount(movie.imdbVotes), color = Muted, fontSize = 13.sp)
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 6.dp),
                ) {
                    movie.genres.forEach { genre ->
                        Surface(shape = RoundedCornerShape(10.dp), color = GenreChip) {
                            Text(
                                genre.name,
                                color = Muted,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }
    }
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
