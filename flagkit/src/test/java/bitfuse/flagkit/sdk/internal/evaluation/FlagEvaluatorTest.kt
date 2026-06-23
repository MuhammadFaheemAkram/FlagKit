package bitfuse.flagkit.sdk.internal.evaluation

import bitfuse.flagkit.sdk.model.FeatureFlag
import bitfuse.flagkit.sdk.model.EvaluationContext
import bitfuse.flagkit.sdk.model.FlagSource
import bitfuse.flagkit.sdk.model.FlagType
import bitfuse.flagkit.sdk.model.TargetAttribute
import bitfuse.flagkit.sdk.model.TargetingOperator
import bitfuse.flagkit.sdk.model.TargetingRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FlagEvaluatorTest {
    private val flags = mutableMapOf<String, FeatureFlag>()
    private val evaluator = FlagEvaluator(flagsProvider = { flags })

    @Test
    fun `evaluates all supported scalar types`() {
        addFlag("enabled", "true", FlagType.BOOLEAN)
        addFlag("theme", "modern", FlagType.STRING)
        addFlag("page_size", "30", FlagType.INT)
        addFlag("discount", "15.5", FlagType.DOUBLE)

        assertTrue(evaluator.isEnabled("enabled", defaultValue = false))
        assertEquals("modern", evaluator.getString("theme", defaultValue = "classic"))
        assertEquals(30, evaluator.getInt("page_size", defaultValue = 20))
        assertEquals(15.5, evaluator.getDouble("discount", defaultValue = 0.0), 0.0)
    }

    @Test
    fun `returns defaults for missing flags`() {
        assertFalse(evaluator.isEnabled("missing", defaultValue = false))
        assertEquals("fallback", evaluator.getString("missing", defaultValue = "fallback"))
        assertEquals(20, evaluator.getInt("missing", defaultValue = 20))
        assertEquals(1.5, evaluator.getDouble("missing", defaultValue = 1.5), 0.0)
    }

    @Test
    fun `returns defaults for malformed values`() {
        addFlag("enabled", "yes", FlagType.BOOLEAN)
        addFlag("page_size", "many", FlagType.INT)
        addFlag("discount", "lots", FlagType.DOUBLE)

        assertTrue(evaluator.isEnabled("enabled", defaultValue = true))
        assertEquals(20, evaluator.getInt("page_size", defaultValue = 20))
        assertEquals(0.0, evaluator.getDouble("discount", defaultValue = 0.0), 0.0)
    }

    @Test
    fun `type mismatch never coerces a value`() {
        addFlag("page_size", "30", FlagType.STRING)

        assertEquals(20, evaluator.getInt("page_size", defaultValue = 20))
    }

    @Test
    fun `generic lookup returns original flag`() {
        val flag = flag("home_config", "{}", FlagType.JSON)
        flags[flag.key] = flag

        assertEquals(flag, evaluator.getValue("home_config"))
        assertNull(evaluator.getValue("missing"))
    }

    @Test
    fun `contextual boolean evaluation applies targeting`() {
        val targetedFlag = flag("pk_home", "true", FlagType.BOOLEAN).copy(
            targetingRules = listOf(
                TargetingRule(TargetAttribute.COUNTRY, TargetingOperator.EQUALS, "PK"),
            ),
        )
        flags[targetedFlag.key] = targetedFlag

        assertTrue(
            evaluator.isEnabled(
                "pk_home",
                EvaluationContext(country = "PK"),
                defaultValue = false,
            ),
        )
        assertFalse(
            evaluator.isEnabled(
                "pk_home",
                EvaluationContext(country = "US"),
                defaultValue = false,
            ),
        )
        assertFalse(evaluator.isEnabled("pk_home", defaultValue = false))
    }

    private fun flag(key: String, value: String, type: FlagType): FeatureFlag = FeatureFlag(
        key = key,
        value = value,
        type = type,
        source = FlagSource.REMOTE,
        lastUpdated = 1L,
    )

    private fun addFlag(key: String, value: String, type: FlagType) {
        val flag = flag(key, value, type)
        flags[flag.key] = flag
    }
}
