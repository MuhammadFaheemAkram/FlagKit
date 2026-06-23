package bitfuse.flagkit.sdk.internal.rollout

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PercentageRolloutEvaluatorTest {
    private val evaluator = PercentageRolloutEvaluator()

    @Test
    fun `same user and flag always produce the same bucket`() {
        val bucket = evaluator.bucket("new_checkout", "user123")

        assertEquals(6_780, bucket)
        repeat(100) {
            assertEquals(bucket, evaluator.bucket("new_checkout", "user123"))
        }
        assertTrue(bucket in 0 until 10_000)
    }

    @Test
    fun `zero and one hundred percent are exact boundaries`() {
        assertFalse(evaluator.isIncluded("flag", "user", percentage = 0))
        assertTrue(evaluator.isIncluded("flag", "user", percentage = 100))
    }

    @Test
    fun `ten twenty-five and fifty percent rollouts approximate allocation`() {
        listOf(10, 25, 50).forEach { percentage ->
            val included = (0 until 20_000).count { index ->
                evaluator.isIncluded("rollout_$percentage", "user_$index", percentage)
            }
            val actualPercentage = included * 100.0 / 20_000

            assertTrue(
                "Expected about $percentage%, got $actualPercentage%",
                abs(actualPercentage - percentage) < 1.5,
            )
        }
    }

    @Test
    fun `rejects invalid rollout configuration`() {
        assertThrows(IllegalArgumentException::class.java) {
            evaluator.isIncluded("flag", "user", percentage = 101)
        }
        assertThrows(IllegalArgumentException::class.java) {
            evaluator.isIncluded("flag", " ", percentage = 50)
        }
    }
}
