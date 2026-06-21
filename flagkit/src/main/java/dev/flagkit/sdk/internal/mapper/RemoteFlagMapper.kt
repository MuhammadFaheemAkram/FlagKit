package dev.flagkit.sdk.internal.mapper

import dev.flagkit.sdk.internal.network.FlagDto
import dev.flagkit.sdk.model.FeatureFlag
import dev.flagkit.sdk.model.FlagSource

internal fun FlagDto.toFeatureFlag(lastUpdated: Long): FeatureFlag {
    require(key.isNotBlank()) { "Remote flag key must not be blank" }
    return FeatureFlag(
        key = key,
        value = value,
        type = type,
        source = FlagSource.REMOTE,
        lastUpdated = lastUpdated,
        rolloutPercentage = rolloutPercentage,
        targetingRules = targetingRules,
    )
}
