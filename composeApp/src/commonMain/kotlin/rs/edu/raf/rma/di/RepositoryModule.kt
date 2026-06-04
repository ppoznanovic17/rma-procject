package rs.edu.raf.rma.di

import org.koin.dsl.bind
import org.koin.dsl.module
import rs.edu.raf.rma.data.repository.AuthRepository
import rs.edu.raf.rma.data.repository.AuthRepositoryImpl
import rs.edu.raf.rma.data.repository.MoviesRepository
import rs.edu.raf.rma.data.repository.MoviesRepositoryImpl
import rs.edu.raf.rma.data.repository.UserDataRepository
import rs.edu.raf.rma.data.repository.UserDataRepositoryImpl

val repositoryModule = module {
    single { MoviesRepositoryImpl(appDatabase = get(), moviesApi = get(), showtimeApi = get()) } bind MoviesRepository::class
    single { UserDataRepositoryImpl(appDatabase = get(), showtimeApi = get()) } bind UserDataRepository::class
    single { AuthRepositoryImpl(authApi = get(), authStore = get(), sessionManager = get(), userDataRepository = get()) } bind AuthRepository::class
}
