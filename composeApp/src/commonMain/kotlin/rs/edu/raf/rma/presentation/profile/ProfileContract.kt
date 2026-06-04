package rs.edu.raf.rma.presentation.profile

interface ProfileContract {
    data class UiState(
        val isLoading: Boolean = true,
        val fullName: String = "",
        val username: String = "",
        val favoriteCount: Int = 0,
        val watchlistCount: Int = 0,
        val bestQuizScore: Double = 0.0,
        val quizzesPlayed: Int = 0,
        val errorMessage: String? = null,
    )

    sealed class UiEvent {
        data object Refresh : UiEvent()
        data object Logout : UiEvent()
    }

    sealed class SideEffect {
        data object NavigateToAuth : SideEffect()
    }
}
