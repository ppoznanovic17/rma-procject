package rs.edu.raf.rma.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import rs.edu.raf.rma.core.auth.AuthStore
import rs.edu.raf.rma.core.auth.model.AuthState
import rs.edu.raf.rma.core.session.SessionManager
import rs.edu.raf.rma.data.repository.AuthRepository
import rs.edu.raf.rma.presentation.auth.AuthLandingScreen
import rs.edu.raf.rma.presentation.auth.LoginScreen
import rs.edu.raf.rma.presentation.auth.SignupScreen
import rs.edu.raf.rma.presentation.library.FavoritesScreen
import rs.edu.raf.rma.presentation.library.WatchlistScreen
import rs.edu.raf.rma.presentation.movies.details.MovieDetailsScreen
import rs.edu.raf.rma.presentation.movies.details.MovieDetailsViewModel
import rs.edu.raf.rma.presentation.movies.filter.FilterMoviesScreen
import rs.edu.raf.rma.presentation.movies.list.MoviesListScreen
import rs.edu.raf.rma.presentation.movies.list.MoviesListViewModel
import rs.edu.raf.rma.presentation.profile.ProfileScreen

const val MOVIE_ID = "movieId"

@Composable
fun ShowtimeNavigation(startDestination: String) {
    val navController = rememberNavController()
    val authStore: AuthStore = koinInject()
    val sessionManager: SessionManager = koinInject()
    val authRepository: AuthRepository = koinInject()
    val authState by authStore.authState.collectAsState()

    LaunchedEffect(sessionManager) {
        sessionManager.forcedLogout.collectLatest {
            navController.navigateToAuthLanding()
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(route = "auth_landing") {
            AuthLandingScreen(
                onLoginClick = { navController.navigateToLogin() },
                onSignupClick = { navController.navigateToSignup() },
            )
        }
        composable(route = "login") {
            LoginScreen(
                onBack = { navController.navigateUp() },
                onLoggedIn = { navController.navigateToMoviesList() },
            )
        }
        composable(route = "signup") {
            SignupScreen(
                onBack = { navController.navigateUp() },
                onSignedUp = { navController.navigateToMoviesList() },
            )
        }
        composable(route = "movies_list") {
            val scope = rememberCoroutineScope()
            val username = when (val state = authState) {
                is AuthState.Authenticated -> state.data.username.orEmpty()
                else -> ""
            }
            val viewModel = koinViewModel<MoviesListViewModel>()
            MoviesListScreen(
                username = username,
                viewModel = viewModel,
                onFilterClick = { navController.navigateToFilter() },
                onMovieClick = { movieId -> navController.navigateToMovieDetails(movieId) },
                onProfileClick = { navController.navigateToProfile() },
                onFavoritesClick = { navController.navigateToFavorites() },
                onWatchlistClick = { navController.navigateToWatchlist() },
                onLogoutClick = {
                    scope.launch {
                        authRepository.logout()
                        navController.navigateToAuthLanding()
                    }
                },
            )
        }
        composable(route = "filter") {
            FilterMoviesScreen(onBack = { navController.navigateUp() })
        }
        composable(route = "profile") {
            ProfileScreen(
                onBack = { navController.navigateUp() },
                onLoggedOut = { navController.navigateToAuthLanding() },
            )
        }
        composable(route = "favorites") {
            FavoritesScreen(
                onBack = { navController.navigateUp() },
                onMovieClick = { movieId -> navController.navigateToMovieDetails(movieId) },
            )
        }
        composable(route = "watchlist") {
            WatchlistScreen(
                onBack = { navController.navigateUp() },
                onMovieClick = { movieId -> navController.navigateToMovieDetails(movieId) },
            )
        }
        composable(
            route = "details/{$MOVIE_ID}",
            arguments = listOf(navArgument(MOVIE_ID) { type = NavType.StringType }),
        ) {
            val viewModel = koinViewModel<MovieDetailsViewModel>()
            MovieDetailsScreen(
                viewModel = viewModel,
                onBack = { navController.navigateUp() },
            )
        }
    }
}

private fun NavController.navigateToAuthLanding() {
    navigate("auth_landing") {
        popUpTo(graph.startDestinationId) { inclusive = true }
    }
}

private fun NavController.navigateToLogin() {
    navigate("login")
}

private fun NavController.navigateToSignup() {
    navigate("signup")
}

private fun NavController.navigateToMoviesList() {
    navigate("movies_list") {
        popUpTo("auth_landing") { inclusive = true }
    }
}

private fun NavController.navigateToFilter() {
    navigate("filter")
}

private fun NavController.navigateToProfile() {
    navigate("profile")
}

private fun NavController.navigateToFavorites() {
    navigate("favorites")
}

private fun NavController.navigateToWatchlist() {
    navigate("watchlist")
}

private fun NavController.navigateToMovieDetails(movieId: String) {
    navigate("details/$movieId")
}

inline val SavedStateHandle.movieId: String?
    get() = get(MOVIE_ID)

inline val SavedStateHandle.movieIdOrThrow: String
    get() = get(MOVIE_ID) ?: throw IllegalStateException("$MOVIE_ID is mandatory and can not be null")
