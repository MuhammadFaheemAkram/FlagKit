package bitfuse.flagkit.sdk

import android.content.Context
import bitfuse.flagkit.sdk.api.FlagKitConfig
import bitfuse.flagkit.sdk.internal.evaluation.FlagEvaluator
import bitfuse.flagkit.sdk.internal.runtime.FlagKitRuntime
import bitfuse.flagkit.sdk.internal.runtime.StatisticsTracker
import bitfuse.flagkit.sdk.model.CacheStatus
import bitfuse.flagkit.sdk.model.EvaluationContext
import bitfuse.flagkit.sdk.model.FeatureFlag
import bitfuse.flagkit.sdk.model.FlagKitStatistics
import bitfuse.flagkit.sdk.model.RefreshState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Main entry point for FlagKit.
 *
 * FlagKit serves a local in-memory snapshot backed by Room and refreshed through a remote API.
 * Typed accessors always return the caller's default when a value is absent or malformed.
 */
public object FlagKit {
    @Volatile
    private var runtime: FlagKitRuntime? = null

    @Volatile
    private var flagIndex: Map<String, FeatureFlag> = emptyMap()

    private val mutableFlags = MutableStateFlow<List<FeatureFlag>>(emptyList())
    private val mutableCacheStatus = MutableStateFlow(CacheStatus.EMPTY)
    private val mutableRefreshState = MutableStateFlow<RefreshState>(RefreshState.Idle)
    private val mutableIsOnline = MutableStateFlow(true)
    private val statisticsTracker = StatisticsTracker()

    @get:JvmStatic
    public val flags: StateFlow<List<FeatureFlag>> = mutableFlags.asStateFlow()

    @get:JvmStatic
    public val cacheStatus: StateFlow<CacheStatus> = mutableCacheStatus.asStateFlow()

    @get:JvmStatic
    public val refreshState: StateFlow<RefreshState> = mutableRefreshState.asStateFlow()

    @get:JvmStatic
    public val isOnline: StateFlow<Boolean> = mutableIsOnline.asStateFlow()

    @get:JvmStatic
    public val statistics: StateFlow<FlagKitStatistics> = statisticsTracker.statistics

    private val evaluator = FlagEvaluator(flagsProvider = { flagIndex })

    @JvmStatic
    @Synchronized
    public fun initialize(context: Context, config: FlagKitConfig) {
        disposeRuntime()
        resetObservableState()
        statisticsTracker.initialize(initializedAt = System.currentTimeMillis())

        val newRuntime = FlagKitRuntime.create(context, config)
        runtime = newRuntime
        newRuntime.start(
            onFlags = {
                if (runtime === newRuntime) {
                    flagIndex = it.associateBy(FeatureFlag::key)
                    mutableFlags.value = it
                    statisticsTracker.recordFlagCount(it.size)
                }
            },
            onCacheStatus = { if (runtime === newRuntime) mutableCacheStatus.value = it },
            onRefreshState = {
                if (runtime === newRuntime) {
                    mutableRefreshState.value = it
                    statisticsTracker.recordRefreshState(it)
                }
            },
            onNetworkStatus = { if (runtime === newRuntime) mutableIsOnline.value = it },
        )
    }

    @JvmStatic
    public fun isEnabled(key: String, defaultValue: Boolean = false): Boolean {
        recordEvaluation()
        return evaluator.isEnabled(key, defaultValue)
    }

    @JvmStatic
    public fun isEnabled(
        key: String,
        userId: String,
        defaultValue: Boolean = false,
    ): Boolean {
        recordEvaluation()
        return evaluator.isEnabled(
            key = key,
            context = EvaluationContext(userId = userId),
            defaultValue = defaultValue,
        )
    }

    @JvmStatic
    public fun isEnabled(
        key: String,
        context: EvaluationContext,
        defaultValue: Boolean = false,
    ): Boolean {
        recordEvaluation()
        return evaluator.isEnabled(key, context, defaultValue)
    }

    @JvmStatic
    public fun getString(key: String, defaultValue: String): String {
        recordEvaluation()
        return evaluator.getString(key, defaultValue)
    }

    @JvmStatic
    public fun getInt(key: String, defaultValue: Int): Int {
        recordEvaluation()
        return evaluator.getInt(key, defaultValue)
    }

    @JvmStatic
    public fun getDouble(key: String, defaultValue: Double): Double {
        recordEvaluation()
        return evaluator.getDouble(key, defaultValue)
    }

    @JvmStatic
    public fun getValue(key: String): FeatureFlag? {
        recordEvaluation()
        return evaluator.getValue(key)
    }

    /** Starts a non-blocking remote refresh. Observe [refreshState] for completion. */
    @JvmStatic
    public fun refresh() {
        ensureInitialized()
        runtime?.refresh()
    }

    /** Clears locally persisted flags without contacting the remote API. */
    @JvmStatic
    public fun clearCache() {
        ensureInitialized()
        statisticsTracker.recordCacheClear()
        runtime?.clearCache()
    }

    @JvmStatic
    @Synchronized
    public fun shutdown() {
        disposeRuntime()
        resetObservableState()
    }

    @JvmStatic
    public fun isInitialized(): Boolean = runtime != null

    private fun disposeRuntime() {
        val currentRuntime = runtime
        runtime = null
        currentRuntime?.shutdown()
    }

    private fun resetObservableState() {
        flagIndex = emptyMap()
        mutableFlags.value = emptyList()
        mutableCacheStatus.value = CacheStatus.EMPTY
        mutableRefreshState.value = RefreshState.Idle
        mutableIsOnline.value = true
        statisticsTracker.reset()
    }

    private fun recordEvaluation() {
        statisticsTracker.recordEvaluation()
    }

    private fun ensureInitialized() {
        checkNotNull(runtime) { "FlagKit.initialize(context, config) must be called first" }
    }
}
