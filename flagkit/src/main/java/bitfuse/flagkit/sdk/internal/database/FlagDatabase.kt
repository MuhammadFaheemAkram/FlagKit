package bitfuse.flagkit.sdk.internal.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration

@Database(
    entities = [FlagEntity::class, TargetingRuleEntity::class],
    version = 2,
    exportSchema = true,
)
internal abstract class FlagDatabase : RoomDatabase() {
    abstract fun flagDao(): FlagDao

    companion object {
        internal const val DATABASE_NAME: String = "flagkit.db"

        fun create(context: Context): FlagDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                FlagDatabase::class.java,
                DATABASE_NAME,
            )
                .addMigrations(MIGRATION_1_2)
                .build()

        internal val MIGRATION_1_2: Migration = Migration(1, 2) { database ->
            database.execSQL("ALTER TABLE flags ADD COLUMN rolloutPercentage INTEGER")
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS targeting_rules (
                    flagKey TEXT NOT NULL,
                    position INTEGER NOT NULL,
                    attribute TEXT NOT NULL,
                    operator TEXT NOT NULL,
                    comparisonValue TEXT NOT NULL,
                    PRIMARY KEY(flagKey, position),
                    FOREIGN KEY(flagKey) REFERENCES flags(`key`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent(),
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS index_targeting_rules_flagKey " +
                    "ON targeting_rules(flagKey)",
            )
        }
    }
}
