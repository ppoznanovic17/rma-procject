package rs.edu.raf.rma.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rs.edu.raf.rma.core.db.AppDatabase
import rs.edu.raf.rma.data.repository.AuthRepository
import rs.edu.raf.rma.data.repository.UserDataRepository

class ProfileViewModel(
    private val userDataRepository: UserDataRepository,
    private val authRepository: AuthRepository,
    appDatabase: AppDatabase,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileContract.UiState())
    val state: StateFlow<ProfileContract.UiState> = _state.asStateFlow()

    private val _effects = Channel<ProfileContract.SideEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(
                userDataRepository.observeProfile(),
                userDataRepository.observeFavoriteCount(),
                userDataRepository.observeWatchlistCount(),
                appDatabase.movieDao().observeQuizStats(),
            ) { profile, favCount, watchCount, quizStats ->
                ProfileContract.UiState(
                    isLoading = false,
                    fullName = profile?.fullName.orEmpty(),
                    username = profile?.username.orEmpty(),
                    favoriteCount = favCount,
                    watchlistCount = watchCount,
                    bestQuizScore = quizStats?.bestScore ?: 0.0,
                    quizzesPlayed = quizStats?.quizzesPlayed ?: 0,
                    errorMessage = null,
                )
            }.collect { uiState ->
                _state.value = uiState
            }
        }
        refresh()
    }

    fun onEvent(event: ProfileContract.UiEvent) {
        when (event) {
            ProfileContract.UiEvent.Refresh -> refresh()
            ProfileContract.UiEvent.Logout -> logout()
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                userDataRepository.refreshProfile()
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Could not refresh profile",
                    )
                }
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _effects.send(ProfileContract.SideEffect.NavigateToAuth)
        }
    }
}
