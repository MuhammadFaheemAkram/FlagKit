package bitfuse.flagkit.sdk.internal.targeting

import bitfuse.flagkit.sdk.model.EvaluationContext
import bitfuse.flagkit.sdk.model.TargetAttribute
import bitfuse.flagkit.sdk.model.TargetingOperator
import bitfuse.flagkit.sdk.model.TargetingRule

internal class TargetingEvaluator {
    fun matches(rules: List<TargetingRule>, context: EvaluationContext?): Boolean {
        if (rules.isEmpty()) return true
        if (context == null) return false
        return rules.all { rule -> matches(rule, context) }
    }

    private fun matches(rule: TargetingRule, context: EvaluationContext): Boolean {
        val actual = when (rule.attribute) {
            TargetAttribute.COUNTRY -> context.country
            TargetAttribute.APP_VERSION -> context.appVersion
            TargetAttribute.USER_ID -> context.userId
        } ?: return false

        return when (rule.operator) {
            TargetingOperator.EQUALS -> when (rule.attribute) {
                TargetAttribute.COUNTRY -> actual.equals(rule.value, ignoreCase = true)
                else -> actual == rule.value
            }
            TargetingOperator.VERSION_GREATER_THAN_OR_EQUAL ->
                AppVersionComparator.isGreaterThanOrEqual(actual, rule.value)
            TargetingOperator.ENDS_WITH -> actual.endsWith(rule.value)
        }
    }
}
