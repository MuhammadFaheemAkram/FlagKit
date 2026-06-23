package bitfuse.flagkit.sdk.internal.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import bitfuse.flagkit.sdk.model.TargetAttribute
import bitfuse.flagkit.sdk.model.TargetingOperator

@Entity(
    tableName = "targeting_rules",
    primaryKeys = ["flagKey", "position"],
    foreignKeys = [
        ForeignKey(
            entity = FlagEntity::class,
            parentColumns = ["key"],
            childColumns = ["flagKey"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("flagKey")],
)
internal data class TargetingRuleEntity(
    val flagKey: String,
    val position: Int,
    val attribute: TargetAttribute,
    val operator: TargetingOperator,
    val comparisonValue: String,
)
