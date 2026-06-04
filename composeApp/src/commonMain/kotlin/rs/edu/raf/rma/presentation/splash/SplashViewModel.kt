package rs.edu.raf.rma.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import rs.edu.raf.rma.core.auth.AuthStore
import rs.edu.raf.rma.core.auth.model.AuthState

enum class BootState {
    Loading,
    Authenticated,
    Unauthenticated,
}

class SplashViewModel(
    private val authStore: AuthStore,
) : ViewModel() {

    private val _bootState = MutableStateFlow(BootState.Loading)
    val bootState: StateFlow<BootState> = _bootState.asStateFlow()

    init {
        viewModelScope.launch {
            val authState = authStore.awaitInitialAuthState()
            delay(800)
            _bootState.value = when (authState) {
                is AuthState.Authenticated -> BootState.Authenticated
                AuthState.Unauthenticated -> BootState.Unauthenticated
            }
        }
    }
}
