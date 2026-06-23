package bitfuse.flagkit.sdk.internal.targeting

import bitfuse.flagkit.sdk.model.EvaluationContext
import bitfuse.flagkit.sdk.model.TargetAttribute
import bitfuse.flagkit.sdk.model.TargetingOperator
import bitfuse.flagkit.sdk.model.TargetingRule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TargetingEvaluatorTest {
    private val evaluator = TargetingEvaluator()

    @Test
    fun `matches country without case sensitivity`() {
        val rule = rule(TargetAttribute.COUNTRY, TargetingOperator.EQUALS, "PK")

        assertTrue(evaluator.matches(listOf(rule), EvaluationContext(country = "pk")))
        assertFalse(evaluator.matches(listOf(rule), EvaluationContext(country = "US")))
    }

    @Test
    fun `compares dotted numeric app versions`() {
        val rule = rule(
            TargetAttribute.APP_VERSION,
            TargetingOperator.VERSION_GREATER_THAN_OR_EQUAL,
            "2.0",
        )

        assertTrue(evaluator.matches(listOf(rule), EvaluationContext(appVersion = "2")))
        assertTrue(evaluator.matches(listOf(rule), EvaluationContext(appVersion = "2.0.1")))
        assertTrue(evaluator.matches(listOf(rule), EvaluationContext(appVersion = "10.0")))
        assertFalse(evaluator.matches(listOf(rule), EvaluationContext(appVersion = "1.10")))
        assertFalse(evaluator.matches(listOf(rule), EvaluationContext(appVersion = "2.0-beta")))
    }

    @Test
    fun `matches user id suffix`() {
        val rule = rule(TargetAttribute.USER_ID, TargetingOperator.ENDS_WITH, "5")

        assertTrue(evaluator.matches(listOf(rule), EvaluationContext(userId = "user125")))
        assertFalse(evaluator.matches(listOf(rule), EvaluationContext(userId = "user124")))
    }

    @Test
    fun `all targeting rules must match`() {
        val rules = listOf(
            rule(TargetAttribute.COUNTRY, TargetingOperator.EQUALS, "PK"),
            rule(TargetAttribute.APP_VERSION, TargetingOperator.VERSION_GREATER_THAN_OR_EQUAL, "2.0"),
            rule(TargetAttribute.USER_ID, TargetingOperator.ENDS_WITH, "5"),
        )

        assertTrue(
            evaluator.matches(
                rules,
                EvaluationContext(userId = "user5", country = "PK", appVersion = "2.1"),
            ),
        )
        assertFalse(
            evaluator.matches(
                rules,
                EvaluationContext(userId = "user4", country = "PK", appVersion = "2.1"),
            ),
        )
    }

    @Test
    fun `missing context fails closed while no rules match everyone`() {
        val rule = rule(TargetAttribute.COUNTRY, TargetingOperator.EQUALS, "PK")

        assertFalse(evaluator.matches(listOf(rule), context = null))
        assertFalse(evaluator.matches(listOf(rule), EvaluationContext(userId = "user")))
        assertTrue(evaluator.matches(emptyList(), context = null))
    }

    @Test
    fun `invalid attribute and operator combinations are rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            rule(
                TargetAttribute.COUNTRY,
                TargetingOperator.VERSION_GREATER_THAN_OR_EQUAL,
                "2.0",
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            rule(TargetAttribute.COUNTRY, TargetingOperator.ENDS_WITH, "K")
        }
    }

    private fun rule(
        attribute: TargetAttribute,
        operator: TargetingOperator,
        value: String,
    ): TargetingRule = TargetingRule(attribute, operator, value)
}
