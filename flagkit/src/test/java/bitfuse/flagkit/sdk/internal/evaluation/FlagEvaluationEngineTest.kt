package bitfuse.flagkit.sdk.internal.evaluation

import bitfuse.flagkit.sdk.internal.rollout.PercentageRolloutEvaluator
import bitfuse.flagkit.sdk.model.EvaluationContext
import bitfuse.flagkit.sdk.model.FeatureFlag
import bitfuse.flagkit.sdk.model.FlagSource
import bitfuse.flagkit.sdk.model.FlagType
import bitfuse.flagkit.sdk.model.TargetAttribute
import bitfuse.flagkit.sdk.model.TargetingOperator
import bitfuse.flagkit.sdk.model.TargetingRule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlagEvaluationEngineTest {
    private val engine = FlagEvaluationEngine()

    @Test
    fun `unconstrained flag is eligible without context`() {
        assertTrue(engine.isEligible(flag(), context = null))
    }

    @Test
    fun `rollout requires user id and uses stable membership`() {
        val flag = flag(rolloutPercentage = 25)
        val rollout = PercentageRolloutEvaluator()
        val includedUser = (0..10_000)
            .map(Int::toString)
            .first { rollout.isIncluded(flag.key, it, 25) }
        val excludedUser = (0..10_000)
            .map(Int::toString)
            .first { !rollout.isIncluded(flag.key, it, 25) }

        assertFalse(engine.isEligible(flag, context = null))
        assertTrue(engine.isEligible(flag, EvaluationContext(userId = includedUser)))
        assertFalse(engine.isEligible(flag, EvaluationContext(userId = excludedUser)))
    }

    @Test
    fun `targeting and rollout must both pass`() {
        val flag = flag(
            rolloutPercentage = 100,
            targetingRules = listOf(
                TargetingRule(TargetAttribute.COUNTRY, TargetingOperator.EQUALS, "PK"),
            ),
        )

        assertTrue(
            engine.isEligible(flag, EvaluationContext(userId = "user", country = "PK")),
        )
        assertFalse(
            engine.isEligible(flag, EvaluationContext(userId = "user", country = "US")),
        )
    }

    private fun flag(
        rolloutPercentage: Int? = null,
        targetingRules: List<TargetingRule> = emptyList(),
    ): FeatureFlag = FeatureFlag(
        key = "new_checkout",
        value = "true",
        type = FlagType.BOOLEAN,
        source = FlagSource.REMOTE,
        lastUpdated = 1L,
        rolloutPercentage = rolloutPercentage,
        targetingRules = targetingRules,
    )
}
