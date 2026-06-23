package bitfuse.flagkit.sdk.internal.cache

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import bitfuse.flagkit.sdk.internal.database.FlagDatabase
import bitfuse.flagkit.sdk.internal.util.TimeProvider
import bitfuse.flagkit.sdk.model.CacheStatus
import bitfuse.flagkit.sdk.model.FeatureFlag
import bitfuse.flagkit.sdk.model.FlagSource
import bitfuse.flagkit.sdk.model.FlagType
import bitfuse.flagkit.sdk.model.TargetAttribute
import bitfuse.flagkit.sdk.model.TargetingOperator
import bitfuse.flagkit.sdk.model.TargetingRule
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class RoomFlagCacheTest {
    private lateinit var database: FlagDatabase
    private lateinit var cache: RoomFlagCache

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, FlagDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        cache = RoomFlagCache(
            flagDao = database.flagDao(),
            cachePolicy = CachePolicy(
                refreshAfterMillis = 1_000,
                expireAfterMillis = 5_000,
            ),
            timeProvider = TimeProvider { 10_000 },
        )
    }

    @After
    fun tearDown() {
        val transactionsDrained = CountDownLatch(1)
        database.transactionExecutor.execute(transactionsDrained::countDown)
        check(transactionsDrained.await(5, TimeUnit.SECONDS)) {
            "Room transactions did not finish before database teardown"
        }
        database.close()
    }

    @Test
    fun mapsAndReplacesCachedFlags() = runTest {
        val flag = featureFlag(updatedAt = 9_500)

        cache.replaceAll(listOf(flag))

        assertEquals(flag, cache.getFlag(flag.key))
        assertEquals(listOf(flag), cache.getFlags())
        assertEquals(CacheStatus.FRESH, cache.getStatus())
    }

    @Test
    fun emitsCacheStatusChanges() = runTest {
        cache.status.test {
            assertEquals(CacheStatus.EMPTY, awaitItem())

            cache.replaceAll(listOf(featureFlag(updatedAt = 9_500)))

            assertEquals(CacheStatus.FRESH, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun persistsRolloutAndOrderedTargetingMetadata() = runTest {
        val rules = listOf(
            TargetingRule(TargetAttribute.COUNTRY, TargetingOperator.EQUALS, "PK"),
            TargetingRule(TargetAttribute.USER_ID, TargetingOperator.ENDS_WITH, "5"),
        )
        val flag = featureFlag(updatedAt = 9_500).copy(
            rolloutPercentage = 25,
            targetingRules = rules,
        )

        cache.replaceAll(listOf(flag))

        assertEquals(flag, cache.getFlag(flag.key))
        assertEquals(rules, cache.getFlag(flag.key)?.targetingRules)
    }

    private fun featureFlag(updatedAt: Long): FeatureFlag = FeatureFlag(
        key = "new_home",
        value = "true",
        type = FlagType.BOOLEAN,
        source = FlagSource.CACHE,
        lastUpdated = updatedAt,
    )
}
