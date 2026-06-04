package rs.edu.raf.rma.presentation.movies.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import rs.edu.raf.rma.data.model.MovieFilters
import rs.edu.raf.rma.data.model.SortOption
import rs.edu.raf.rma.data.model.catalogKey
import rs.edu.raf.rma.data.repository.MoviesRepository
import rs.edu.raf.rma.presentation.store.MovieFiltersStore

class MoviesListViewModel(
    private val moviesRepository: MoviesRepository,
    private val movieFiltersStore: MovieFiltersStore,
) : ViewModel() {

    private val _state = MutableStateFlow(
        MoviesListContract.UiState(
            pagedMovies = moviesRepository
                .observePagedCatalog("")
                .cachedIn(viewModelScope),
        ),
    )
    val state = _state.asStateFlow()

    private fun setState(reducer: MoviesListContract.UiState.() -> MoviesListContract.UiState) {
        _state.getAndUpdate(reducer)
    }

    private val events = MutableSharedFlow<MoviesListContract.UiEvent>()
    fun setEvent(event: MoviesListContract.UiEvent) {
        viewModelScope.launch { events.emit(event) }
    }

    init {
        observeEvents()
        observeCatalogParams()
        refresh()
    }

    private fun observeEvents() {
        viewModelScope.launch {
            events.collect { event ->
                when (event) {
                    MoviesListContract.UiEvent.Refresh -> refresh()
                    is MoviesListContract.UiEvent.ChangeSort ->
                        setState { copy(sortOption = event.sortOption) }
                }
            }
        }
    }

    private fun observeCatalogParams() {
        viewModelScope.launch {
            combine(
                movieFiltersStore.filters,
                _state.map { it.sortOption }.distinctUntilChanged(),
            ) { filters, sort ->
                Triple(filters, sort, catalogKey(sort, filters))
            }.distinctUntilChanged().collect { (filters, sort, key) ->
                val previousKey = catalogKey(_state.value.sortOption, _state.value.filters)
                setState {
                    copy(
                        filters = filters,
                        sortOption = sort,
                        pagedMovies = moviesRepository.observePagedCatalog(key).cachedIn(viewModelScope),
                    )
                }
                if (previousKey != key) {
                    refreshCatalog(key, sort, filters)
                }
            }
        }
    }

    private fun refresh() {
        val filters = movieFiltersStore.filters.value
        val sort = _state.value.sortOption
        refreshCatalog(catalogKey(sort, filters), sort, filters)
    }

    private fun refreshCatalog(key: String, sort: SortOption, filters: MovieFilters) {
        viewModelScope.launch {
            setState { copy(isRefreshing = true, error = null) }
            runCatching {
                moviesRepository.refreshCatalog(key, sort, filters)
            }.onFailure { throwable ->
                setState { copy(error = throwable) }
            }
            setState { copy(isRefreshing = false) }
        }
    }
}
