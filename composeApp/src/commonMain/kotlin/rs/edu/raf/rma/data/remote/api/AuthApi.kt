package rs.edu.raf.rma.data.remote.api

import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.POST
import rs.edu.raf.rma.data.remote.dto.AuthResponseDto
import rs.edu.raf.rma.data.remote.dto.LoginRequestDto
import rs.edu.raf.rma.data.remote.dto.SignupRequestDto

interface AuthApi {

    @POST("auth/signup")
    suspend fun signup(@Body body: SignupRequestDto): AuthResponseDto

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): AuthResponseDto
}
