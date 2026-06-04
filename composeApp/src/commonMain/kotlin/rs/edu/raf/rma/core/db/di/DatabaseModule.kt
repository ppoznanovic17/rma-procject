package rs.edu.raf.rma.core.db.di

import org.koin.core.module.Module
import org.koin.dsl.module
import rs.edu.raf.rma.core.db.AppDatabase
import rs.edu.raf.rma.core.db.buildAppDatabase

expect fun databaseModule(): Module

fun databaseModuleCommon(buildDatabase: () -> AppDatabase): Module = module {
    single<AppDatabase> { buildDatabase() }
}
