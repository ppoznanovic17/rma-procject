package rs.edu.raf.rma.presentation.movies.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.backhandler.BackHandler
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import rs.edu.raf.rma.data.model.SortOption
import rs.edu.raf.rma.presentation.common.ShowtimeAccentRed
import rs.edu.raf.rma.presentation.common.ShowtimeBackground
import rs.edu.raf.rma.presentation.common.ShowtimeCard
import rs.edu.raf.rma.presentation.common.ShowtimeColorScheme
import rs.edu.raf.rma.presentation.common.ShowtimeMuted
import rs.edu.raf.rma.presentation.movies.components.PremiereMovieCard

@Composable
fun MoviesListScreen(
    username: String,
    onFilterClick: () -> Unit,
    onMovieClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onLogoutClick: () -> Unit,
    viewModel: MoviesListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    MoviesListScreen(
        state = state,
        username = username,
        onFilterClick = onFilterClick,
        onMovieClick = onMovieClick,
        onProfileClick = onProfileClick,
        onFavoritesClick = onFavoritesClick,
        onWatchlistClick = onWatchlistClick,
        onLogoutClick = onLogoutClick,
        eventPublisher = viewModel::setEvent,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun MoviesListScreen(
    state: MoviesListContract.UiState,
    username: String,
    onFilterClick: () -> Unit,
    onMovieClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onLogoutClick: () -> Unit,
    eventPublisher: (MoviesListContract.UiEvent) -> Unit,
) {
    val pagedMovies = state.pagedMovies.collectAsLazyPagingItems()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    MaterialTheme(colorScheme = ShowtimeColorScheme) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(modifier = Modifier.width(300.dp)) {
                    Text(
                        text = username.ifBlank { "Showtime" },
                        modifier = Modifier.padding(24.dp),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    ListItem(
                        headlineContent = { Text("Movies") },
                        modifier = Modifier.clickable { scope.launch { drawerState.close() } },
                    )
                    ListItem(
                        headlineContent = { Text("Profile") },
                        modifier = Modifier.clickable {
                            scope.launch { drawerState.close() }
                            onProfileClick()
                        },
                    )
                    ListItem(
                        headlineContent = { Text("Favorite") },
                        modifier = Modifier.clickable {
                            scope.launch { drawerState.close() }
                            onFavoritesClick()
                        },
                    )
                    ListItem(
                        headlineContent = { Text("Watchlist") },
                        modifier = Modifier.clickable {
                            scope.launch { drawerState.close() }
                            onWatchlistClick()
                        },
                    )
                    ListItem(
                        headlineContent = { Text("Log out") },
                        modifier = Modifier.clickable {
                            scope.launch { drawerState.close() }
                            onLogoutClick()
                        },
                    )
                }
            },
        ) {
            Scaffold(containerColor = ShowtimeBackground) { paddingValues ->
                val refreshState = pagedMovies.loadState.refresh
                val errorMessage = state.error?.message
                    ?: (refreshState as? LoadState.Error)?.error?.message
                when {
                    errorMessage != null && pagedMovies.itemCount == 0 -> {
                        ErrorContent(
                            message = errorMessage,
                            onRetry = { eventPublisher(MoviesListContract.UiEvent.Refresh) },
                            modifier = Modifier.padding(paddingValues),
                        )
                    }
                    refreshState is LoadState.Loading && pagedMovies.itemCount == 0 && !state.isRefreshing -> {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(paddingValues),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = ShowtimeAccentRed)
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ShowtimeBackground)
                                .padding(paddingValues)
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            item {
                                ShowtimeHeader(
                                    activeFilterCount = state.activeFiltersCount,
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    onFilterClick = onFilterClick,
                                )
                            }
                            item {
                                SortAndCountRow(
                                    selectedSort = state.sortOption,
                                    movieCountLabel = "${pagedMovies.itemCount} movies",
                                    onSortSelected = {
                                        eventPublisher(MoviesListContract.UiEvent.ChangeSort(it))
                                    },
                                )
                            }
                            items(
                                count = pagedMovies.itemCount,
                                key = pagedMovies.itemKey { it.id },
                            ) { index ->
                                val movie = pagedMovies[index]
                                if (movie != null) {
                                    PremiereMovieCard(movie = movie, onClick = { onMovieClick(movie.id) })
                                }
                            }
                            if (pagedMovies.loadState.append is LoadState.Loading) {
                                item {
                                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = ShowtimeAccentRed)
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(8.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(message, color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = ShowtimeAccentRed)) {
            Text("Retry")
        }
    }
}

@Composable
private fun ShowtimeHeader(
    activeFilterCount: Int,
    onMenuClick: () -> Unit,
    onFilterClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
            }
            Text("🎬", fontSize = 26.sp)
            Text("Showtime", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Button(
            onClick = onFilterClick,
            colors = ButtonDefaults.buttonColors(containerColor = ShowtimeAccentRed),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Text(if (activeFilterCount > 0) "Filter ($activeFilterCount)" else "Filter", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SortAndCountRow(
    selectedSort: SortOption,
    movieCountLabel: String,
    onSortSelected: (SortOption) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        var expanded by remember { mutableStateOf(false) }
        Box {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF252F3F),
                modifier = Modifier.clip(RoundedCornerShape(24.dp)).clickable { expanded = true },
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text("Sort: ", color = ShowtimeMuted, fontSize = 14.sp)
                    Text("${selectedSort.displayName} ↓", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = ShowtimeCard) {
                SortOption.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.displayName, color = Color.White) },
                        onClick = { onSortSelected(option); expanded = false },
                    )
                }
            }
        }
        Text(movieCountLabel, color = ShowtimeMuted, fontSize = 13.sp)
    }
}
