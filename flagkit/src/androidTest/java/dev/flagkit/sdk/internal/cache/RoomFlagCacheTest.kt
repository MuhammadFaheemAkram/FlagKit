package dev.flagkit.sdk.internal.cache

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import dev.flagkit.sdk.internal.database.FlagDatabase
import dev.flagkit.sdk.internal.util.TimeProvider
import dev.flagkit.sdk.model.CacheStatus
import dev.flagkit.sdk.model.FeatureFlag
import dev.flagkit.sdk.model.FlagSource
import dev.flagkit.sdk.model.FlagType
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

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

    private fun featureFlag(updatedAt: Long): FeatureFlag = FeatureFlag(
        key = "new_home",
        value = "true",
        type = FlagType.BOOLEAN,
        source = FlagSource.CACHE,
        lastUpdated = updatedAt,
    )
}
