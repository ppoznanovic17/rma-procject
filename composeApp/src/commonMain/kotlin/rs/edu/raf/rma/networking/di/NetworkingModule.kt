package rs.edu.raf.rma.networking.di

import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.SetupRequest
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.runBlocking
import org.koin.core.qualifier.named
import org.koin.dsl.module
import rs.edu.raf.rma.core.auth.AuthStore
import rs.edu.raf.rma.core.auth.model.AuthState
import rs.edu.raf.rma.core.session.SessionManager
import rs.edu.raf.rma.data.remote.api.AuthApi
import rs.edu.raf.rma.data.remote.api.MoviesApi
import rs.edu.raf.rma.data.remote.api.ShowtimeApi
import rs.edu.raf.rma.data.remote.api.createAuthApi
import rs.edu.raf.rma.data.remote.api.createMoviesApi
import rs.edu.raf.rma.data.remote.api.createShowtimeApi
import rs.edu.raf.rma.networking.HttpClientFactory

private val UnauthenticatedKtorfit = named("UnauthenticatedKtorfit")
private val AuthenticatedKtorfit = named("AuthenticatedKtorfit")

val networkingModule = module {

    single<HttpClient>(Qualifiers.Unauthenticated) {
        HttpClientFactory.createHttpClientWithDefaultConfig()
    }

    single<HttpClient>(Qualifiers.Authenticated) {
        val authStoreLazy: Lazy<AuthStore> = inject()
        val sessionManagerLazy: Lazy<SessionManager> = inject()
        HttpClientFactory.createHttpClientWithDefaultConfig {
            installAuthPlugin(authStoreLazy, sessionManagerLazy)
        }
    }

    single(UnauthenticatedKtorfit) {
        Ktorfit.Builder()
            .httpClient(get<HttpClient>(Qualifiers.Unauthenticated))
            .baseUrl("https://rma.finlab.rs/")
            .build()
    }

    single(AuthenticatedKtorfit) {
        Ktorfit.Builder()
            .httpClient(get<HttpClient>(Qualifiers.Authenticated))
            .baseUrl("https://rma.finlab.rs/")
            .build()
    }

    single<MoviesApi> {
        get<Ktorfit>(UnauthenticatedKtorfit).createMoviesApi()
    }

    single<AuthApi> {
        get<Ktorfit>(UnauthenticatedKtorfit).createAuthApi()
    }

    single<ShowtimeApi> {
        get<Ktorfit>(AuthenticatedKtorfit).createShowtimeApi()
    }
}

private fun HttpClientConfig<*>.installAuthPlugin(
    authStoreLazy: Lazy<AuthStore>,
    sessionManagerLazy: Lazy<SessionManager>,
) = install(createClientPlugin("AuthPlugin") {

    on(SetupRequest) { request ->
        val authStore = authStoreLazy.value
        when (val authState = authStore.authState.value) {
            is AuthState.Authenticated -> {
                request.header(
                    key = HttpHeaders.Authorization,
                    value = "Bearer ${authState.data.accessToken}",
                )
            }
            AuthState.Unauthenticated -> Unit
        }
    }

    on(Send) { request ->
        val originalCall = proceed(request)

        originalCall.response.run {
            if (status != HttpStatusCode.Unauthorized) {
                return@run originalCall
            }

            runBlocking {
                sessionManagerLazy.value.forceLogout()
            }
            originalCall
        }
    }
})
