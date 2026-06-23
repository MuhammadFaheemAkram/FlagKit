package bitfuse.flagkit.sdk.internal.monitor

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeNetworkMonitorTest {
    @Test
    fun `publishes online and offline transitions`() = runTest {
        val monitor = FakeNetworkMonitor(initialIsOnline = false)

        monitor.isOnline.test {
            assertFalse(awaitItem())

            monitor.setOnline(true)
            assertTrue(awaitItem())

            monitor.setOnline(false)
            assertFalse(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
