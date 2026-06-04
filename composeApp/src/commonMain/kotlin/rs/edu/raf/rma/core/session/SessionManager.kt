package rs.edu.raf.rma.core.session

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import rs.edu.raf.rma.core.auth.AuthStore
import rs.edu.raf.rma.data.repository.UserDataRepository

class SessionManager(
    private val authStore: AuthStore,
    private val userDataRepository: UserDataRepository,
) {
    private val _forcedLogout = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val forcedLogout: SharedFlow<Unit> = _forcedLogout.asSharedFlow()

    suspend fun forceLogout() {
        authStore.clearAuthData()
        userDataRepository.clearUserLocalData()
        _forcedLogout.emit(Unit)
    }
}
