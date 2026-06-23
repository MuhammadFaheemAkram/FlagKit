package bitfuse.flagkit.sdk.internal.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import bitfuse.flagkit.sdk.model.FlagSource
import bitfuse.flagkit.sdk.model.FlagType

@Entity(tableName = "flags")
internal data class FlagEntity(
    @PrimaryKey val key: String,
    val value: String,
    val type: FlagType,
    val source: FlagSource,
    val lastUpdated: Long,
    val rolloutPercentage: Int? = null,
)
