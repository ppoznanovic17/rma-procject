package rs.edu.raf.rma

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import rs.edu.raf.rma.data.repository.MoviesRepository
import rs.edu.raf.rma.presentation.navigation.ShowtimeNavigation
import rs.edu.raf.rma.presentation.splash.BootState
import rs.edu.raf.rma.presentation.splash.SplashScreen
import rs.edu.raf.rma.presentation.splash.SplashViewModel
import rs.edu.raf.rma.presentation.store.ImageConfigStore

@Composable
fun App() {
    val splashViewModel: SplashViewModel = koinViewModel()
    val bootState by splashViewModel.bootState.collectAsState()
    val imageConfigStore: ImageConfigStore = koinInject()
    val moviesRepository: MoviesRepository = koinInject()

    LaunchedEffect(Unit) {
        runCatching { moviesRepository.getImageConfig() }
            .onSuccess { imageConfigStore.set(it) }
    }

    when (bootState) {
        BootState.Loading -> SplashScreen()
        BootState.Authenticated -> ShowtimeNavigation(startDestination = "movies_list")
        BootState.Unauthenticated -> ShowtimeNavigation(startDestination = "auth_landing")
    }
}
