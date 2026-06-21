package dev.flagkit.sdk.internal.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal interface FlagDao {
    @Upsert
    suspend fun upsertFlag(flag: FlagEntity)

    @Upsert
    suspend fun upsertFlags(flags: List<FlagEntity>)

    @Query("SELECT * FROM flags ORDER BY `key`")
    fun observeAll(): Flow<List<FlagEntity>>

    @Query("SELECT * FROM flags ORDER BY `key`")
    suspend fun getAll(): List<FlagEntity>

    @Query("SELECT * FROM flags WHERE `key` = :key LIMIT 1")
    suspend fun getByKey(key: String): FlagEntity?

    @Query("DELETE FROM flags")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(flags: List<FlagEntity>) {
        clear()
        upsertFlags(flags)
    }
}
