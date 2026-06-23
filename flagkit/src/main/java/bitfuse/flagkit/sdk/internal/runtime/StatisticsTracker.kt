package bitfuse.flagkit.sdk.internal.runtime

import bitfuse.flagkit.sdk.model.FlagKitStatistics
import bitfuse.flagkit.sdk.model.RefreshState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class StatisticsTracker {
    private val mutableStatistics = MutableStateFlow(FlagKitStatistics())
    val statistics: StateFlow<FlagKitStatistics> = mutableStatistics.asStateFlow()

    fun initialize(initializedAt: Long) {
        mutableStatistics.value = FlagKitStatistics(initializedAt = initializedAt)
    }

    fun recordFlagCount(flagCount: Int) {
        mutableStatistics.update { it.copy(flagCount = flagCount) }
    }

    fun recordEvaluation() {
        mutableStatistics.update {
            it.copy(evaluationCount = it.evaluationCount + 1)
        }
    }

    fun recordCacheClear() {
        mutableStatistics.update {
            it.copy(cacheClearCount = it.cacheClearCount + 1)
        }
    }

    fun recordRefreshState(state: RefreshState) {
        mutableStatistics.update { statistics ->
            when (state) {
                RefreshState.Idle,
                RefreshState.Refreshing,
                -> statistics

                is RefreshState.Succeeded -> statistics.copy(
                    successfulRefreshCount = statistics.successfulRefreshCount + 1,
                    lastSuccessfulRefreshAt = state.completedAt,
                )

                is RefreshState.Failed -> statistics.copy(
                    failedRefreshCount = statistics.failedRefreshCount + 1,
                )
            }
        }
    }

    fun reset() {
        mutableStatistics.value = FlagKitStatistics()
    }
}
