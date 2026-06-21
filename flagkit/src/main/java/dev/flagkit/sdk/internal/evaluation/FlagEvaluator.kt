package dev.flagkit.sdk.internal.evaluation

import dev.flagkit.sdk.model.FeatureFlag
import dev.flagkit.sdk.model.FlagType

internal class FlagEvaluator(
    private val flagsProvider: () -> Map<String, FeatureFlag>,
) {
    fun isEnabled(key: String, defaultValue: Boolean): Boolean =
        typedFlag(key, FlagType.BOOLEAN)?.value?.toBooleanStrictOrNull() ?: defaultValue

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
