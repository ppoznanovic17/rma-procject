package rs.edu.raf.rma.data.repository

import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import rs.edu.raf.rma.core.auth.AuthStore
import rs.edu.raf.rma.core.auth.model.AuthData
import rs.edu.raf.rma.core.session.SessionManager
import rs.edu.raf.rma.data.remote.api.AuthApi
import rs.edu.raf.rma.data.remote.dto.LoginRequestDto
import rs.edu.raf.rma.data.remote.dto.SignupRequestDto

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val authStore: AuthStore,
    private val sessionManager: SessionManager,
    private val userDataRepository: UserDataRepository,
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<Unit> {
        return runCatching {
            val response = authApi.login(
                LoginRequestDto(username = username.trim(), password = password),
            )
            persistAuth(response.accessToken, response.user.id, response.user.username, response.user.fullName)
        }.mapError()
    }

    override suspend fun signup(fullName: String, username: String, password: String): Result<Unit> {
        return runCatching {
            val response = authApi.signup(
                SignupRequestDto(
                    fullName = fullName.trim(),
                    username = username.trim(),
                    password = password,
                ),
            )
            persistAuth(response.accessToken, response.user.id, response.user.username, response.user.fullName)
        }.mapError()
    }

    override suspend fun logout() {
        sessionManager.forceLogout()
    }

    private suspend fun persistAuth(
        token: String,
        userId: Int,
        username: String,
        fullName: String,
    ) {
        authStore.setAuthData(
            AuthData(
                accessToken = token,
                userId = userId,
                username = username,
                fullName = fullName,
            ),
        )
        userDataRepository.refreshProfile()
    }

    private fun Result<Unit>.mapError(): Result<Unit> {
        return exceptionOrNull()?.let { throwable ->
            Result.failure(mapThrowable(throwable))
        } ?: this
    }

    private fun mapThrowable(throwable: Throwable): Throwable {
        if (throwable is ResponseException) {
            val error = when (throwable.response.status) {
                HttpStatusCode.Unauthorized -> AuthError.InvalidCredentials
                HttpStatusCode.Conflict -> AuthError.UsernameTaken
                HttpStatusCode.BadRequest -> AuthError.Validation
                else -> AuthError.Network
            }
            return AuthException(error)
        }
        return AuthException(AuthError.Network)
    }
}

class AuthException(val error: AuthError) : Exception()
