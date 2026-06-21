package dev.flagkit.sdk.internal.evaluation

import dev.flagkit.sdk.internal.rollout.PercentageRolloutEvaluator
import dev.flagkit.sdk.internal.targeting.TargetingEvaluator
import dev.flagkit.sdk.model.EvaluationContext
import dev.flagkit.sdk.model.FeatureFlag

internal class FlagEvaluationEngine(
    private val rolloutEvaluator: PercentageRolloutEvaluator = PercentageRolloutEvaluator(),
    private val targetingEvaluator: TargetingEvaluator = TargetingEvaluator(),
) {
    fun isEligible(flag: FeatureFlag, context: EvaluationContext?): Boolean {
        if (!targetingEvaluator.matches(flag.targetingRules, context)) return false

        val percentage = flag.rolloutPercentage ?: return true
        val userId = context?.userId ?: return false
        return rolloutEvaluator.isIncluded(flag.key, userId, percentage)
    }
}
