package dev.flagkit.sdk

import android.content.Context
import dev.flagkit.sdk.api.FlagKitConfig
import dev.flagkit.sdk.internal.evaluation.FlagEvaluator
import dev.flagkit.sdk.internal.runtime.FlagKitRuntime
import dev.flagkit.sdk.model.CacheStatus
import dev.flagkit.sdk.model.EvaluationContext
import dev.flagkit.sdk.model.FeatureFlag
import dev.flagkit.sdk.model.RefreshState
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

    @get:JvmStatic
    public val flags: StateFlow<List<FeatureFlag>> = mutableFlags.asStateFlow()

    @get:JvmStatic
    public val cacheStatus: StateFlow<CacheStatus> = mutableCacheStatus.asStateFlow()

    @get:JvmStatic
    public val refreshState: StateFlow<RefreshState> = mutableRefreshState.asStateFlow()

    private val evaluator = FlagEvaluator(flagsProvider = { flagIndex })

    @JvmStatic
    @Synchronized
    public fun initialize(context: Context, config: FlagKitConfig) {
        disposeRuntime()
        resetObservableState()

        val newRuntime = FlagKitRuntime.create(context, config)
        runtime = newRuntime
        newRuntime.start(
            onFlags = {
                if (runtime === newRuntime) {
                    flagIndex = it.associateBy(FeatureFlag::key)
                    mutableFlags.value = it
                }
            },
            onCacheStatus = { if (runtime === newRuntime) mutableCacheStatus.value = it },
            onRefreshState = { if (runtime === newRuntime) mutableRefreshState.value = it },
        )
    }

    @JvmStatic
    public fun isEnabled(key: String, defaultValue: Boolean = false): Boolean =
        evaluator.isEnabled(key, defaultValue)

    @JvmStatic
    public fun isEnabled(
        key: String,
        userId: String,
        defaultValue: Boolean = false,
    ): Boolean = evaluator.isEnabled(
        key = key,
        context = EvaluationContext(userId = userId),
        defaultValue = defaultValue,
    )

    @JvmStatic
    public fun isEnabled(
        key: String,
        context: EvaluationContext,
        defaultValue: Boolean = false,
    ): Boolean = evaluator.isEnabled(key, context, defaultValue)

    @JvmStatic
    public fun getString(key: String, defaultValue: String): String =
        evaluator.getString(key, defaultValue)

    @JvmStatic
    public fun getInt(key: String, defaultValue: Int): Int =
        evaluator.getInt(key, defaultValue)

    @JvmStatic
    public fun getDouble(key: String, defaultValue: Double): Double =
        evaluator.getDouble(key, defaultValue)

    @JvmStatic
    public fun getValue(key: String): FeatureFlag? = evaluator.getValue(key)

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
    }

    private fun ensureInitialized() {
        checkNotNull(runtime) { "FlagKit.initialize(context, config) must be called first" }
    }
}
