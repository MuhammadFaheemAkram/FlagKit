package bitfuse.flagkit.sdk

import bitfuse.flagkit.sdk.internal.cache.CachePolicy
import bitfuse.flagkit.sdk.model.CacheStatus
import bitfuse.flagkit.sdk.model.FeatureFlag
import bitfuse.flagkit.sdk.model.FlagSource
import bitfuse.flagkit.sdk.model.FlagType
import org.junit.Assert.assertEquals
import org.junit.Test

class CachePolicyTest {
    private val policy = CachePolicy(
        refreshAfterMillis = 1_000,
        expireAfterMillis = 5_000,
    )

    @Test
    fun `empty cache is empty`() {
        assertEquals(CacheStatus.EMPTY, policy.evaluate(emptyList(), nowMillis = 10_000))
    }

    @Test
    fun `cache before refresh threshold is fresh`() {
        assertEquals(CacheStatus.FRESH, policy.evaluate(flags(updatedAt = 9_001), nowMillis = 10_000))
    }

    @Test
    fun `cache at refresh threshold is stale`() {
        assertEquals(CacheStatus.STALE, policy.evaluate(flags(updatedAt = 9_000), nowMillis = 10_000))
    }

    @Test
    fun `cache at expiration threshold is expired`() {
        assertEquals(CacheStatus.EXPIRED, policy.evaluate(flags(updatedAt = 5_000), nowMillis = 10_000))
    }

    @Test
    fun `oldest flag determines the status`() {
        val flags = listOf(flag("fresh", 9_500), flag("old", 4_999))

        assertEquals(CacheStatus.EXPIRED, policy.evaluate(flags, nowMillis = 10_000))
    }

    @Test
    fun `future timestamp is treated as fresh`() {
        assertEquals(CacheStatus.FRESH, policy.evaluate(flags(updatedAt = 11_000), nowMillis = 10_000))
    }

    private fun flags(updatedAt: Long): List<FeatureFlag> = listOf(flag("test", updatedAt))

    private fun flag(key: String, updatedAt: Long): FeatureFlag = FeatureFlag(
        key = key,
        value = "true",
        type = FlagType.BOOLEAN,
        source = FlagSource.CACHE,
        lastUpdated = updatedAt,
    )
}
