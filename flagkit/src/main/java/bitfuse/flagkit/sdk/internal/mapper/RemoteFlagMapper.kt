package bitfuse.flagkit.sdk.internal.mapper

import bitfuse.flagkit.sdk.internal.network.FlagDto
import bitfuse.flagkit.sdk.model.FeatureFlag
import bitfuse.flagkit.sdk.model.FlagSource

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
