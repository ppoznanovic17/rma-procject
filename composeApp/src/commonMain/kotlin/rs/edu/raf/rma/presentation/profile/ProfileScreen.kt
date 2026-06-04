package rs.edu.raf.rma.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import rs.edu.raf.rma.presentation.common.ShowtimeAccentRed
import rs.edu.raf.rma.presentation.common.ShowtimeBackground
import rs.edu.raf.rma.presentation.common.ShowtimeCard
import rs.edu.raf.rma.presentation.common.ShowtimeColorScheme

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProfileContract.SideEffect.NavigateToAuth -> onLoggedOut()
            }
        }
    }

    MaterialTheme(colorScheme = ShowtimeColorScheme) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ShowtimeBackground)
                .padding(16.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("Profile", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            if (state.isLoading) {
                CircularProgressIndicator(color = ShowtimeAccentRed, modifier = Modifier.padding(24.dp))
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                StatCard("Full name", state.fullName)
                StatCard("Username", state.username)
                StatCard("Favorite movies", state.favoriteCount.toString())
                StatCard("Watchlist movies", state.watchlistCount.toString())
                StatCard("Best quiz score", "%.2f".format(state.bestQuizScore))
                StatCard("Quizzes played", state.quizzesPlayed.toString())
                state.errorMessage?.let {
                    Text(it, color = ShowtimeAccentRed, modifier = Modifier.padding(vertical = 8.dp))
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { viewModel.onEvent(ProfileContract.UiEvent.Logout) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ShowtimeAccentRed),
                ) {
                    Text("Log out")
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String) {
    Surface(
        color = ShowtimeCard,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, color = Color(0xFF8B95A5))
            Text(value, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}
