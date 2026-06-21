package dev.flagkit.sdk.internal.mapper

import dev.flagkit.sdk.internal.database.FlagEntity
import dev.flagkit.sdk.internal.database.FlagWithRules
import dev.flagkit.sdk.internal.database.TargetingRuleEntity
import dev.flagkit.sdk.model.FeatureFlag
import dev.flagkit.sdk.model.TargetingRule

internal fun FlagEntity.toModel(): FeatureFlag = FeatureFlag(
    key = key,
    value = value,
    type = type,
    source = source,
    lastUpdated = lastUpdated,
    rolloutPercentage = rolloutPercentage,
)

internal fun FlagWithRules.toModel(): FeatureFlag = FeatureFlag(
    key = flag.key,
    value = flag.value,
    type = flag.type,
    source = flag.source,
    lastUpdated = flag.lastUpdated,
    rolloutPercentage = flag.rolloutPercentage,
    targetingRules = rules
        .sortedBy(TargetingRuleEntity::position)
        .map { TargetingRule(it.attribute, it.operator, it.comparisonValue) },
)

internal fun FeatureFlag.toEntity(): FlagEntity = FlagEntity(
    key = key,
    value = value,
    type = type,
    source = source,
    lastUpdated = lastUpdated,
    rolloutPercentage = rolloutPercentage,
)

internal fun FeatureFlag.toTargetingRuleEntities(): List<TargetingRuleEntity> =
    targetingRules.mapIndexed { index, rule ->
        TargetingRuleEntity(
            flagKey = key,
            position = index,
            attribute = rule.attribute,
            operator = rule.operator,
            comparisonValue = rule.value,
        )
    }
