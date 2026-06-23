package bitfuse.flagkit.sdk.internal.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTargetingRules(rules: List<TargetingRuleEntity>)

    @Query("SELECT * FROM flags ORDER BY `key`")
    fun observeAll(): Flow<List<FlagEntity>>

    @Transaction
    @Query("SELECT * FROM flags ORDER BY `key`")
    fun observeAllWithRules(): Flow<List<FlagWithRules>>

    @Query("SELECT * FROM flags ORDER BY `key`")
    suspend fun getAll(): List<FlagEntity>

    @Transaction
    @Query("SELECT * FROM flags ORDER BY `key`")
    suspend fun getAllWithRules(): List<FlagWithRules>

    @Query("SELECT * FROM flags WHERE `key` = :key LIMIT 1")
    suspend fun getByKey(key: String): FlagEntity?

    @Transaction
    @Query("SELECT * FROM flags WHERE `key` = :key LIMIT 1")
    suspend fun getByKeyWithRules(key: String): FlagWithRules?

    @Query("DELETE FROM flags")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(
        flags: List<FlagEntity>,
        rules: List<TargetingRuleEntity>,
    ) {
        clear()
        upsertFlags(flags)
        insertTargetingRules(rules)
    }
}
