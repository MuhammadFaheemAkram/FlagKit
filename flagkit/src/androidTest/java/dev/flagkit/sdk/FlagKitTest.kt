package dev.flagkit.sdk

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import dev.flagkit.sdk.api.FlagKitConfig
import dev.flagkit.sdk.internal.database.FlagDatabase
import dev.flagkit.sdk.model.FlagType
import dev.flagkit.sdk.model.RefreshState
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
            assertFalse(FlagKit.isEnabled("new_checkout", defaultValue = true))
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
