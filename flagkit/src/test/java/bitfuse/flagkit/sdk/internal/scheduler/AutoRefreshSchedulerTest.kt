package bitfuse.flagkit.sdk.internal.scheduler

import bitfuse.flagkit.sdk.internal.monitor.FakeNetworkMonitor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AutoRefreshSchedulerTest {
    @Test
    fun `refreshes on reconnection and at intervals only while online`() = runTest {
        val monitor = FakeNetworkMonitor(initialIsOnline = false)
        var onlineCount = 0
        var intervalCount = 0
        val scheduler = AutoRefreshScheduler(
            scope = backgroundScope,
            networkMonitor = monitor,
            intervalMillis = 1_000,
            onOnline = { onlineCount += 1 },
            onInterval = { intervalCount += 1 },
        )

        scheduler.start()
        runCurrent()
        assertEquals(0, onlineCount)

        monitor.setOnline(true)
        runCurrent()
        assertEquals(1, onlineCount)

        advanceTimeBy(999)
        runCurrent()
        assertEquals(0, intervalCount)

        advanceTimeBy(1)
        runCurrent()
        assertEquals(1, intervalCount)

        monitor.setOnline(false)
        runCurrent()
        advanceTimeBy(5_000)
        runCurrent()
        assertEquals(1, intervalCount)

        monitor.setOnline(true)
        runCurrent()
        assertEquals(2, onlineCount)

        scheduler.stop()
    }

    @Test
    fun `start is idempotent`() = runTest {
        val monitor = FakeNetworkMonitor(initialIsOnline = true)
        var onlineCount = 0
        val scheduler = AutoRefreshScheduler(
            scope = backgroundScope,
            networkMonitor = monitor,
            intervalMillis = 1_000,
            onOnline = { onlineCount += 1 },
            onInterval = {},
        )

        scheduler.start()
        scheduler.start()
        runCurrent()

        assertEquals(1, onlineCount)
        scheduler.stop()
    }
}
