package rs.edu.raf.rma.di

import org.koin.dsl.module
import rs.edu.raf.rma.presentation.store.ImageConfigStore
import rs.edu.raf.rma.presentation.store.MovieFiltersStore

val appModule = module {
    single { ImageConfigStore() }
    single { MovieFiltersStore() }
}
