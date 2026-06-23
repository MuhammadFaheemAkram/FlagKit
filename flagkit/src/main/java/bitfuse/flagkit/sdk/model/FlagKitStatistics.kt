package bitfuse.flagkit.sdk.model

/** Operational counters useful for diagnostics and debug tooling. */
public data class FlagKitStatistics(
    val initializedAt: Long? = null,
    val flagCount: Int = 0,
    val evaluationCount: Long = 0,
    val successfulRefreshCount: Long = 0,
    val failedRefreshCount: Long = 0,
    val cacheClearCount: Long = 0,
    val lastSuccessfulRefreshAt: Long? = null,
)
