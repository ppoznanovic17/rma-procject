package rs.edu.raf.rma.data.repository

sealed class AuthError {
    data object Network : AuthError()
    data object InvalidCredentials : AuthError()
    data object UsernameTaken : AuthError()
    data object Validation : AuthError()
    data class Unknown(val message: String?) : AuthError()
}

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<Unit>
    suspend fun signup(fullName: String, username: String, password: String): Result<Unit>
    suspend fun logout()
}
