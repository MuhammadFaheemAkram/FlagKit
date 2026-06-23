package bitfuse.flagkit.sdk.internal.repository

import app.cash.turbine.test
import bitfuse.flagkit.sdk.internal.cache.FlagCache
import bitfuse.flagkit.sdk.internal.monitor.FakeNetworkMonitor
import bitfuse.flagkit.sdk.internal.network.FlagDto
import bitfuse.flagkit.sdk.internal.network.RemoteConfigApi
import bitfuse.flagkit.sdk.internal.util.TimeProvider
import bitfuse.flagkit.sdk.model.CacheStatus
import bitfuse.flagkit.sdk.model.FeatureFlag
import bitfuse.flagkit.sdk.model.FlagSource
import bitfuse.flagkit.sdk.model.FlagType
import bitfuse.flagkit.sdk.model.RefreshState
import bitfuse.flagkit.sdk.model.TargetAttribute
import bitfuse.flagkit.sdk.model.TargetingOperator
import bitfuse.flagkit.sdk.model.TargetingRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineFirstFlagRepositoryTest {
    private val remoteConfigApi = mockk<RemoteConfigApi>()
    private val networkMonitor = FakeNetworkMonitor(initialIsOnline = true)

    @Test
    fun `serves cached flags before any remote request`() = runTest {
        val cached = featureFlag("cached", "true", FlagSource.CACHE, updatedAt = 1L)
        val repository = repository(cache = InMemoryFlagCache(listOf(cached)))

        repository.flags.test {
            assertEquals(listOf(cached), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 0) { remoteConfigApi.fetchFlags() }
    }

    @Test
    fun `refresh maps and atomically replaces cached flags`() = runTest {
        val gate = CompletableDeferred<Unit>()
        coEvery { remoteConfigApi.fetchFlags() } coAnswers {
            gate.await()
            listOf(
                FlagDto(
                    key = "new_home",
                    value = "true",
                    type = FlagType.BOOLEAN,
                    rolloutPercentage = 25,
                    targetingRules = listOf(
                        TargetingRule(
                            TargetAttribute.COUNTRY,
                            TargetingOperator.EQUALS,
                            "PK",
                        ),
                    ),
                ),
            )
        }
        val cache = InMemoryFlagCache()
        val repository = repository(cache)

        repository.refreshState.test {
            assertEquals(RefreshState.Idle, awaitItem())
            val result = async { repository.refresh() }
            assertEquals(RefreshState.Refreshing, awaitItem())

            gate.complete(Unit)

            assertEquals(RefreshState.Succeeded(flagCount = 1, completedAt = 5_000L), awaitItem())
            assertTrue(result.await().isSuccess)
            assertEquals(
                listOf(
                    featureFlag("new_home", "true", FlagSource.REMOTE, updatedAt = 5_000L).copy(
                        rolloutPercentage = 25,
                        targetingRules = listOf(
                            TargetingRule(
                                TargetAttribute.COUNTRY,
                                TargetingOperator.EQUALS,
                                "PK",
                            ),
                        ),
                    ),
                ),
                cache.getFlags(),
            )
            assertEquals(1, cache.replaceCount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `remote failure preserves cached flags`() = runTest {
        val cached = featureFlag("cached", "true", FlagSource.CACHE, updatedAt = 1L)
        val cache = InMemoryFlagCache(listOf(cached))
        coEvery { remoteConfigApi.fetchFlags() } throws IOException("offline")
        val repository = repository(cache)

        val result = repository.refresh()

        assertTrue(result.isFailure)
        assertEquals(listOf(cached), cache.getFlags())
        assertEquals(0, cache.replaceCount)
        assertEquals(
            RefreshState.Failed(message = "offline", hasCachedFlags = true),
            repository.refreshState.value,
        )
    }

    @Test
    fun `invalid duplicate remote keys preserve previous cache`() = runTest {
        val cached = featureFlag("cached", "true", FlagSource.CACHE, updatedAt = 1L)
        val cache = InMemoryFlagCache(listOf(cached))
        coEvery { remoteConfigApi.fetchFlags() } returns listOf(
            FlagDto("duplicate", "true", FlagType.BOOLEAN),
            FlagDto("duplicate", "false", FlagType.BOOLEAN),
        )
        val repository = repository(cache)

        val result = repository.refresh()

        assertTrue(result.isFailure)
        assertEquals(listOf(cached), cache.getFlags())
        assertEquals(0, cache.replaceCount)
    }

    @Test
    fun `clear cache delegates to local storage`() = runTest {
        val cache = InMemoryFlagCache(
            listOf(featureFlag("cached", "true", FlagSource.CACHE, updatedAt = 1L)),
        )
        val repository = repository(cache)

        repository.clearCache()

        assertTrue(cache.getFlags().isEmpty())
        assertEquals(CacheStatus.EMPTY, cache.getStatus())
    }

    @Test
    fun `offline refresh fails without calling remote and keeps cache`() = runTest {
        val cached = featureFlag("cached", "true", FlagSource.CACHE, updatedAt = 1L)
        val cache = InMemoryFlagCache(listOf(cached))
        networkMonitor.setOnline(false)
        val repository = repository(cache)

        val result = repository.refresh()

        assertTrue(result.isFailure)
        assertEquals(listOf(cached), cache.getFlags())
        assertEquals(
            RefreshState.Failed(
                message = "Network is offline",
                hasCachedFlags = true,
            ),
            repository.refreshState.value,
        )
        coVerify(exactly = 0) { remoteConfigApi.fetchFlags() }
    }

    private fun repository(cache: FlagCache): OfflineFirstFlagRepository =
        OfflineFirstFlagRepository(
            cache = cache,
            remoteConfigApi = remoteConfigApi,
            networkMonitor = networkMonitor,
            timeProvider = TimeProvider { 5_000L },
        )

    private fun featureFlag(
        key: String,
        value: String,
        source: FlagSource,
        updatedAt: Long,
    ): FeatureFlag = FeatureFlag(
        key = key,
        value = value,
        type = FlagType.BOOLEAN,
        source = source,
        lastUpdated = updatedAt,
    )

    private class InMemoryFlagCache(
        initialFlags: List<FeatureFlag> = emptyList(),
    ) : FlagCache {
        private val mutableFlags = MutableStateFlow(initialFlags)
        private val mutableStatus = MutableStateFlow(
            if (initialFlags.isEmpty()) CacheStatus.EMPTY else CacheStatus.FRESH,
        )

        override val flags: Flow<List<FeatureFlag>> = mutableFlags
        override val status: Flow<CacheStatus> = mutableStatus
        var replaceCount: Int = 0
            private set

        override suspend fun getFlag(key: String): FeatureFlag? =
            mutableFlags.value.firstOrNull { it.key == key }

        override suspend fun getFlags(): List<FeatureFlag> = mutableFlags.value

        override suspend fun getStatus(): CacheStatus = mutableStatus.value

        override suspend fun replaceAll(flags: List<FeatureFlag>) {
            replaceCount += 1
            mutableFlags.value = flags
            mutableStatus.value = if (flags.isEmpty()) CacheStatus.EMPTY else CacheStatus.FRESH
        }

        override suspend fun clear() {
            mutableFlags.value = emptyList()
            mutableStatus.value = CacheStatus.EMPTY
        }
    }
}
