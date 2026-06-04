package rs.edu.raf.rma.presentation.movies.filter

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import rs.edu.raf.rma.presentation.store.MovieFiltersStore
import kotlin.math.round

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterMoviesScreen(
    onBack: () -> Unit,
    viewModel: FilterMoviesViewModel = koinViewModel()
) {
    val movieFiltersStore: MovieFiltersStore = koinInject()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.setInitialFilters(movieFiltersStore.filters.value)
    }

    val yearLow = (state.minYear ?: 1950).toFloat()
    val yearHigh = (state.maxYear ?: 2026).toFloat()
    val yearRange = if (yearLow <= yearHigh) yearLow..yearHigh else yearHigh..yearLow

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filter Movies") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.onIntent(FilterMoviesIntent.ClearAll) }
                    ) {
                        Text("Clear All")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (state.isLoadingGenres) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = {
                        viewModel.onSearchChanged(it)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Search") },
                    placeholder = { Text("Movie title") }
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Genre",
                        style = MaterialTheme.typography.titleMedium
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = state.selectedGenreId == null,
                            onClick = {
                                viewModel.onGenreSelected(null)
                            },
                            label = { Text("All") }
                        )

                        state.genres.forEach { genre ->
                            FilterChip(
                                selected = state.selectedGenreId == genre.id,
                                onClick = {
                                    viewModel.onGenreSelected(genre.id)
                                },
                                label = { Text(genre.name) }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Year range: ${yearRange.start.toInt()} - ${yearRange.endInclusive.toInt()}",
                        style = MaterialTheme.typography.titleMedium
                    )

                    RangeSlider(
                        value = yearRange,
                        onValueChange = { newRange ->
                            viewModel.onYearRangeChanged(
                                minYear = newRange.start.toInt(),
                                maxYear = newRange.endInclusive.toInt()
                            )
                        },
                        valueRange = 1950f..2026f
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val ratingText = formatOneDecimal(state.minRating.toDouble())

                    Text(
                        text = "Minimum rating: $ratingText",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Slider(
                        value = state.minRating,
                        onValueChange = {
                            viewModel.onRatingChanged(it)
                        },
                        valueRange = 0f..10f,
                        steps = 19
                    )
                }

                Spacer(modifier = Modifier.weight(1f, fill = false))

                Button(
                    onClick = {
                        val filters = viewModel.buildFilters()
                        viewModel.onIntent(FilterMoviesIntent.ApplyFilters(filters))
                        movieFiltersStore.apply(filters)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Apply Filters")
                }
            }
        }
    }
}

private fun formatOneDecimal(value: Double): String {
    val rounded = round(value * 10) / 10
    return if (rounded % 1.0 == 0.0) {
        "${rounded.toInt()}.0"
    } else {
        rounded.toString()
    }
}