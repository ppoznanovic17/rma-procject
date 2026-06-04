package rs.edu.raf.rma.presentation.auth

interface LoginContract {
    data class UiState(
        val username: String = "",
        val password: String = "",
        val isLoading: Boolean = false,
        val errorMessage: String? = null,
    )

    sealed class UiEvent {
        data class UsernameChanged(val value: String) : UiEvent()
        data class PasswordChanged(val value: String) : UiEvent()
        data object Submit : UiEvent()
    }

    sealed class SideEffect {
        data object NavigateToMain : SideEffect()
    }
}
