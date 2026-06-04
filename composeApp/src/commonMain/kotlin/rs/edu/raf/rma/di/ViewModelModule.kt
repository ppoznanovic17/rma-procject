package rs.edu.raf.rma.di

import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import rs.edu.raf.rma.presentation.auth.LoginViewModel
import rs.edu.raf.rma.presentation.auth.SignupViewModel
import rs.edu.raf.rma.presentation.library.FavoritesViewModel
import rs.edu.raf.rma.presentation.library.WatchlistViewModel
import rs.edu.raf.rma.presentation.movies.details.MovieDetailsViewModel
import rs.edu.raf.rma.presentation.movies.filter.FilterMoviesViewModel
import rs.edu.raf.rma.presentation.movies.list.MoviesListViewModel
import rs.edu.raf.rma.presentation.profile.ProfileViewModel
import rs.edu.raf.rma.presentation.splash.SplashViewModel

val viewModelModule = module {
    viewModelOf(::SplashViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::SignupViewModel)
    viewModelOf(::MoviesListViewModel)
    viewModel { FilterMoviesViewModel(get()) }
    viewModelOf(::MovieDetailsViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::FavoritesViewModel)
    viewModelOf(::WatchlistViewModel)
}
