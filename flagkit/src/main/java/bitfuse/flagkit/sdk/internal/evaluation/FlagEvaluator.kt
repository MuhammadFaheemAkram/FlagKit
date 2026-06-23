package bitfuse.flagkit.sdk.internal.evaluation

import bitfuse.flagkit.sdk.model.FeatureFlag
import bitfuse.flagkit.sdk.model.FlagType
import bitfuse.flagkit.sdk.model.EvaluationContext

internal class FlagEvaluator(
    private val flagsProvider: () -> Map<String, FeatureFlag>,
    private val evaluationEngine: FlagEvaluationEngine = FlagEvaluationEngine(),
) {
    fun isEnabled(key: String, defaultValue: Boolean): Boolean =
        isEnabled(key, context = null, defaultValue = defaultValue)

    fun isEnabled(
        key: String,
        context: EvaluationContext?,
        defaultValue: Boolean,
    ): Boolean {
        val flag = typedFlag(key, FlagType.BOOLEAN) ?: return defaultValue
        val value = flag.value.toBooleanStrictOrNull() ?: return defaultValue
        return if (evaluationEngine.isEligible(flag, context)) value else defaultValue
    }

    fun getString(key: String, defaultValue: String): String =
        typedFlag(key, FlagType.STRING)?.value ?: defaultValue

    fun getInt(key: String, defaultValue: Int): Int =
        typedFlag(key, FlagType.INT)?.value?.toIntOrNull() ?: defaultValue

    fun getDouble(key: String, defaultValue: Double): Double =
        typedFlag(key, FlagType.DOUBLE)?.value?.toDoubleOrNull() ?: defaultValue

    fun getValue(key: String): FeatureFlag? = flagsProvider()[key]

    private fun typedFlag(key: String, expectedType: FlagType): FeatureFlag? =
        flagsProvider()[key]?.takeIf { it.type == expectedType }
}
