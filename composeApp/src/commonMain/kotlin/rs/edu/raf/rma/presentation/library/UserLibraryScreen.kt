package rs.edu.raf.rma.presentation.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import rs.edu.raf.rma.presentation.common.ShowtimeAccentRed
import rs.edu.raf.rma.presentation.common.ShowtimeBackground
import rs.edu.raf.rma.presentation.common.ShowtimeColorScheme
import rs.edu.raf.rma.presentation.movies.components.PremiereMovieCard

@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onMovieClick: (String) -> Unit,
    viewModel: FavoritesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    UserLibraryContent(
        title = "Favorite",
        state = state,
        onBack = onBack,
        onMovieClick = onMovieClick,
        onRefresh = { viewModel.onEvent(UserLibraryContract.UiEvent.Refresh) },
        onRemove = { viewModel.onEvent(UserLibraryContract.UiEvent.Remove(it)) },
        onClearSnackbar = { viewModel.onEvent(UserLibraryContract.UiEvent.ClearSnackbar) },
    )
}

@Composable
fun WatchlistScreen(
    onBack: () -> Unit,
    onMovieClick: (String) -> Unit,
    viewModel: WatchlistViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    UserLibraryContent(
        title = "Watchlist",
        state = state,
        onBack = onBack,
        onMovieClick = onMovieClick,
        onRefresh = { viewModel.onEvent(UserLibraryContract.UiEvent.Refresh) },
        onRemove = { viewModel.onEvent(UserLibraryContract.UiEvent.Remove(it)) },
        onClearSnackbar = { viewModel.onEvent(UserLibraryContract.UiEvent.ClearSnackbar) },
    )
}

@Composable
private fun UserLibraryContent(
    title: String,
    state: UserLibraryContract.UiState,
    onBack: () -> Unit,
    onMovieClick: (String) -> Unit,
    onRefresh: () -> Unit,
    onRemove: (String) -> Unit,
    onClearSnackbar: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            onClearSnackbar()
        }
    }

    MaterialTheme(colorScheme = ShowtimeColorScheme) {
        Scaffold(
            containerColor = ShowtimeBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.padding(8.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                when {
                    state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ShowtimeAccentRed)
                    }
                    state.errorMessage != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(state.errorMessage ?: "Error", color = Color.White)
                            TextButton(onClick = onRefresh) { Text("Retry") }
                        }
                    }
                    state.movies.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No movies yet", color = Color(0xFF8B95A5))
                    }
                    else -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.movies, key = { it.id }) { movie ->
                            Box {
                                PremiereMovieCard(movie = movie, onClick = { onMovieClick(movie.id) })
                                IconButton(
                                    onClick = { onRemove(movie.id) },
                                    modifier = Modifier.align(Alignment.TopEnd),
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = ShowtimeAccentRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
