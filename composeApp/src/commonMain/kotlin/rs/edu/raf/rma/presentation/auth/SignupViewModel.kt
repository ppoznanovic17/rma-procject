package rs.edu.raf.rma.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rs.edu.raf.rma.data.repository.AuthError
import rs.edu.raf.rma.data.repository.AuthException
import rs.edu.raf.rma.data.repository.AuthRepository

class SignupViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SignupContract.UiState())
    val state: StateFlow<SignupContract.UiState> = _state.asStateFlow()

    private val _effects = Channel<SignupContract.SideEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: SignupContract.UiEvent) {
        when (event) {
            is SignupContract.UiEvent.FullNameChanged ->
                _state.update { it.copy(fullName = event.value, errorMessage = null) }
            is SignupContract.UiEvent.UsernameChanged ->
                _state.update { it.copy(username = event.value, errorMessage = null) }
            is SignupContract.UiEvent.PasswordChanged ->
                _state.update { it.copy(password = event.value, errorMessage = null) }
            SignupContract.UiEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val current = _state.value
        when {
            current.fullName.isBlank() || current.username.isBlank() || current.password.isBlank() -> {
                _state.update { it.copy(errorMessage = "All fields are required") }
            }
            !USERNAME_REGEX.matches(current.username) -> {
                _state.update { it.copy(errorMessage = "Username must be at least 3 characters (letters, digits, underscore)") }
            }
            current.password.length < 8 -> {
                _state.update { it.copy(errorMessage = "Password must be at least 8 characters") }
            }
            else -> viewModelScope.launch {
                _state.update { it.copy(isLoading = true, errorMessage = null) }
                authRepository.signup(current.fullName, current.username, current.password)
                    .onSuccess {
                        _state.update { it.copy(isLoading = false) }
                        _effects.send(SignupContract.SideEffect.NavigateToMain)
                    }
                    .onFailure { throwable ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = mapError(throwable),
                            )
                        }
                    }
            }
        }
    }

    private fun mapError(throwable: Throwable): String = when (throwable) {
        is AuthException -> when (throwable.error) {
            AuthError.UsernameTaken -> "Username is already taken"
            AuthError.Validation -> "Invalid input. Check all fields."
            AuthError.Network -> "Network error. Please try again."
            AuthError.InvalidCredentials -> "Could not create account"
            is AuthError.Unknown -> throwable.error.message ?: "Unknown error"
        }
        else -> throwable.message ?: "Network error. Please try again."
    }

    companion object {
        private val USERNAME_REGEX = Regex("^[a-zA-Z0-9_]{3,}$")
    }
}
