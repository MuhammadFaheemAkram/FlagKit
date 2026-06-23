package bitfuse.flagkit.sdk

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import bitfuse.flagkit.sdk.api.FlagKitConfig
import bitfuse.flagkit.sdk.internal.database.FlagDatabase
import bitfuse.flagkit.sdk.internal.rollout.PercentageRolloutEvaluator
import bitfuse.flagkit.sdk.model.EvaluationContext
import bitfuse.flagkit.sdk.model.FlagType
import bitfuse.flagkit.sdk.model.RefreshState
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FlagKitTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        FlagKit.shutdown()
        context.deleteDatabase(FlagDatabase.DATABASE_NAME)
    }

    @After
    fun tearDown() {
        FlagKit.shutdown()
        context.deleteDatabase(FlagDatabase.DATABASE_NAME)
    }

    @Test
    fun initializeHydratesTypedAccessorsFromRemote() = runTest {
        FlagKit.initialize(context, FlagKitConfig(apiKey = "test_key"))

        FlagKit.flags.test {
            var current = awaitItem()
            while (current.isEmpty()) {
                current = awaitItem()
            }

            assertTrue(FlagKit.isInitialized())
            assertTrue(FlagKit.isEnabled("new_home_screen"))
            assertFalse(FlagKit.isEnabled("new_checkout"))
            assertEquals("modern", FlagKit.getString("home_theme", "classic"))
            assertEquals(30, FlagKit.getInt("feed_page_size", 20))
            assertEquals(15.5, FlagKit.getDouble("discount_percentage", 0.0), 0.0)
            assertEquals(99, FlagKit.getInt("missing", 99))
            assertEquals(FlagType.JSON, FlagKit.getValue("home_config")?.type)
            assertNotNull(FlagKit.getValue("new_home_screen"))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun manualRefreshAndClearCachePublishStateChanges() = runTest {
        FlagKit.initialize(context, FlagKitConfig(apiKey = "test_key"))
        awaitRemoteFlags()

        FlagKit.refreshState.test {
            awaitItem()
            FlagKit.refresh()
            assertEquals(RefreshState.Refreshing, awaitItem())
            assertTrue(awaitItem() is RefreshState.Succeeded)
            cancelAndIgnoreRemainingEvents()
        }

        FlagKit.flags.test {
            assertTrue(awaitItem().isNotEmpty())
            FlagKit.clearCache()
            var current = awaitItem()
            while (current.isNotEmpty()) {
                current = awaitItem()
            }
            assertTrue(current.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun contextualEvaluationAppliesRolloutAndTargeting() = runTest {
        FlagKit.initialize(context, FlagKitConfig(apiKey = "test_key"))
        awaitRemoteFlags()

        val rollout = PercentageRolloutEvaluator()
        val includedUser = (0..10_000)
            .map(Int::toString)
            .first { rollout.isIncluded("new_checkout", it, 25) }
        val excludedUser = (0..10_000)
            .map(Int::toString)
            .first { !rollout.isIncluded("new_checkout", it, 25) }

        assertTrue(FlagKit.isEnabled("new_checkout", userId = includedUser))
        assertFalse(FlagKit.isEnabled("new_checkout", userId = excludedUser))
        assertEquals(
            FlagKit.isEnabled("new_checkout", userId = includedUser),
            FlagKit.isEnabled("new_checkout", userId = includedUser),
        )
        assertTrue(
            FlagKit.isEnabled(
                "pk_home_banner",
                EvaluationContext(country = "PK"),
            ),
        )
        assertFalse(
            FlagKit.isEnabled(
                "pk_home_banner",
                EvaluationContext(country = "US"),
            ),
        )
        assertTrue(
            FlagKit.isEnabled(
                "version_two_feed",
                EvaluationContext(appVersion = "2.1"),
            ),
        )
        assertTrue(
            FlagKit.isEnabled(
                "suffix_experiment",
                EvaluationContext(userId = "user125"),
            ),
        )
    }

    @Test
    fun statisticsTrackSdkUsageAndManagementActions() = runTest {
        FlagKit.initialize(context, FlagKitConfig(apiKey = "test_key"))
        awaitRemoteFlags()

        FlagKit.statistics.test {
            var current = awaitItem()
            while (current.successfulRefreshCount < 1) {
                current = awaitItem()
            }
            assertEquals(9, current.flagCount)
            assertNotNull(current.initializedAt)
            assertNotNull(current.lastSuccessfulRefreshAt)
            cancelAndIgnoreRemainingEvents()
        }
        assertTrue(FlagKit.isOnline.value)

        val initialEvaluations = FlagKit.statistics.value.evaluationCount
        FlagKit.isEnabled("new_home_screen")
        FlagKit.getString("home_theme", "classic")
        FlagKit.getInt("feed_page_size", 20)
        FlagKit.getDouble("discount_percentage", 0.0)
        FlagKit.getValue("home_config")

        assertEquals(
            initialEvaluations + 5,
            FlagKit.statistics.value.evaluationCount,
        )

        FlagKit.clearCache()
        assertEquals(1, FlagKit.statistics.value.cacheClearCount)
    }

    private suspend fun awaitRemoteFlags() {
        FlagKit.flags.test {
            var current = awaitItem()
            while (current.isEmpty()) {
                current = awaitItem()
            }
            cancelAndIgnoreRemainingEvents()
        }
    }
}
