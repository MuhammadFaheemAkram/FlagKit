package bitfuse.flagkit.sdk.internal.runtime

import bitfuse.flagkit.sdk.model.FlagKitStatistics
import bitfuse.flagkit.sdk.model.RefreshState
import org.junit.Assert.assertEquals
import org.junit.Test

class StatisticsTrackerTest {
    private val tracker = StatisticsTracker()

    @Test
    fun `tracks lifecycle evaluations flags and cache clears`() {
        tracker.initialize(initializedAt = 100L)
        tracker.recordFlagCount(9)
        tracker.recordEvaluation()
        tracker.recordEvaluation()
        tracker.recordCacheClear()

        assertEquals(
            FlagKitStatistics(
                initializedAt = 100L,
                flagCount = 9,
                evaluationCount = 2,
                cacheClearCount = 1,
            ),
            tracker.statistics.value,
        )
    }

    @Test
    fun `tracks successful and failed refreshes`() {
        tracker.recordRefreshState(RefreshState.Refreshing)
        tracker.recordRefreshState(
            RefreshState.Succeeded(flagCount = 9, completedAt = 500L),
        )
        tracker.recordRefreshState(
            RefreshState.Failed(message = "offline", hasCachedFlags = true),
        )

        assertEquals(1, tracker.statistics.value.successfulRefreshCount)
        assertEquals(1, tracker.statistics.value.failedRefreshCount)
        assertEquals(500L, tracker.statistics.value.lastSuccessfulRefreshAt)
    }

    @Test
    fun `reset clears all statistics`() {
        tracker.initialize(initializedAt = 100L)
        tracker.recordEvaluation()

        tracker.reset()

        assertEquals(FlagKitStatistics(), tracker.statistics.value)
    }
}
