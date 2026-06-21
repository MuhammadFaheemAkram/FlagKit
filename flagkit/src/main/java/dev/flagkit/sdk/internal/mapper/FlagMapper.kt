package dev.flagkit.sdk.internal.mapper

import dev.flagkit.sdk.internal.database.FlagEntity
import dev.flagkit.sdk.model.FeatureFlag

internal fun FlagEntity.toModel(): FeatureFlag = FeatureFlag(
    key = key,
    value = value,
    type = type,
    source = source,
    lastUpdated = lastUpdated,
)

internal fun FeatureFlag.toEntity(): FlagEntity = FlagEntity(
    key = key,
    value = value,
    type = type,
    source = source,
    lastUpdated = lastUpdated,
)
