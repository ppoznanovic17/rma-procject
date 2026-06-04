package rs.edu.raf.rma.core.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import rs.edu.raf.rma.data.db.dao.MovieDao
import rs.edu.raf.rma.data.db.entity.CatalogEntryEntity
import rs.edu.raf.rma.data.db.entity.CastMemberEntity
import rs.edu.raf.rma.data.db.entity.MovieDetailEntity
import rs.edu.raf.rma.data.db.entity.MovieEntity
import rs.edu.raf.rma.data.db.entity.MovieUserFlagsEntity
import rs.edu.raf.rma.data.db.entity.QuizStatsEntity
import rs.edu.raf.rma.data.db.entity.UserProfileEntity

@Database(
    entities = [
        MovieEntity::class,
        CatalogEntryEntity::class,
        MovieDetailEntity::class,
        CastMemberEntity::class,
        MovieUserFlagsEntity::class,
        UserProfileEntity::class,
        QuizStatsEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

fun buildAppDatabase(
    builder: RoomDatabase.Builder<AppDatabase>,
): AppDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .fallbackToDestructiveMigration(dropAllTables = true)
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
