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

class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginContract.UiState())
    val state: StateFlow<LoginContract.UiState> = _state.asStateFlow()

    private val _effects = Channel<LoginContract.SideEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: LoginContract.UiEvent) {
        when (event) {
            is LoginContract.UiEvent.UsernameChanged ->
                _state.update { it.copy(username = event.value, errorMessage = null) }
            is LoginContract.UiEvent.PasswordChanged ->
                _state.update { it.copy(password = event.value, errorMessage = null) }
            LoginContract.UiEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val current = _state.value
        if (current.username.isBlank() || current.password.isBlank()) {
            _state.update { it.copy(errorMessage = "All fields are required") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.login(current.username, current.password)
                .onSuccess {
                    _state.update { it.copy(isLoading = false) }
                    _effects.send(LoginContract.SideEffect.NavigateToMain)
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

    private fun mapError(throwable: Throwable): String = when (throwable) {
        is AuthException -> when (throwable.error) {
            AuthError.InvalidCredentials -> "Invalid username or password"
            AuthError.Network -> "Network error. Please try again."
            AuthError.Validation -> "Invalid input"
            AuthError.UsernameTaken -> "Username already taken"
            is AuthError.Unknown -> throwable.error.message ?: "Unknown error"
        }
        else -> throwable.message ?: "Network error. Please try again."
    }
}
