package dev.flagkit.sdk.internal.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FlagEntity::class],
    version = 1,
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
            ).build()
    }
}
