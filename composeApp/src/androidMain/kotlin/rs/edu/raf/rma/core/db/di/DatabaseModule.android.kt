package rs.edu.raf.rma.core.db.di

import org.koin.core.module.Module
import org.koin.dsl.module
import rs.edu.raf.rma.AppContextHolder
import rs.edu.raf.rma.core.db.buildAppDatabase
import rs.edu.raf.rma.core.db.getDatabaseBuilder

actual fun databaseModule(): Module = module {
    includes(
        databaseModuleCommon {
            buildAppDatabase(
                builder = getDatabaseBuilder(context = AppContextHolder.appContext),
            )
        },
    )
}
