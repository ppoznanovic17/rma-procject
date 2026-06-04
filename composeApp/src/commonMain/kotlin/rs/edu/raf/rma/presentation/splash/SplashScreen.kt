package rs.edu.raf.rma.presentation.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import rs.edu.raf.rma.presentation.common.ShowtimeAccentRed
import rs.edu.raf.rma.presentation.common.ShowtimeBackground

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ShowtimeBackground),
        contentAlignment = Alignment.Center,
    ) {
        Text("🎬 Showtime", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        CircularProgressIndicator(
            color = ShowtimeAccentRed,
            modifier = Modifier.align(Alignment.BottomCenter).background(Color.Transparent),
        )
    }
}
