package bitfuse.flagkit.sdk.internal.evaluation

import bitfuse.flagkit.sdk.internal.rollout.PercentageRolloutEvaluator
import bitfuse.flagkit.sdk.internal.targeting.TargetingEvaluator
import bitfuse.flagkit.sdk.model.EvaluationContext
import bitfuse.flagkit.sdk.model.FeatureFlag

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
