package bitfuse.flagkit.sdk.internal.database

import androidx.room.Embedded
import androidx.room.Relation

internal data class FlagWithRules(
    @Embedded val flag: FlagEntity,
    @Relation(
        parentColumn = "key",
        entityColumn = "flagKey",
    )
    val rules: List<TargetingRuleEntity>,
)
