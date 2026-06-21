package dev.flagkit.sdk

import android.content.Context
import dev.flagkit.sdk.api.FlagKitConfig
import dev.flagkit.sdk.internal.FlagKitState
import dev.flagkit.sdk.model.FeatureFlag

/**
 * Main entry point for FlagKit.
 *
 * Phase 1 establishes the public contract and safe default behavior. Remote values and
 * persistent cache hydration are introduced in later phases without changing this API.
 */
public object FlagKit {
    @Volatile
    private var state: FlagKitState? = null

    @JvmStatic
    public fun initialize(context: Context, config: FlagKitConfig) {
        state = FlagKitState(
            applicationContext = context.applicationContext,
            config = config,
        )
    }

    @JvmStatic
    public fun isEnabled(key: String, defaultValue: Boolean = false): Boolean =
        valueFor(key)?.toBooleanStrictOrNull() ?: defaultValue

    @JvmStatic
    public fun getString(key: String, defaultValue: String): String =
        valueFor(key) ?: defaultValue

    @JvmStatic
    public fun getInt(key: String, defaultValue: Int): Int =
        valueFor(key)?.toIntOrNull() ?: defaultValue

    @JvmStatic
    public fun getDouble(key: String, defaultValue: Double): Double =
        valueFor(key)?.toDoubleOrNull() ?: defaultValue

    @JvmStatic
    public fun getValue(key: String): FeatureFlag? = state?.flags?.get(key)

    /** Requests a refresh. The remote pipeline is connected in Phase 3. */
    @JvmStatic
    public fun refresh() {
        ensureInitialized()
    }

    /** Clears persisted values. Storage is connected in Phase 2. */
    @JvmStatic
    public fun clearCache() {
        state = state?.copy(flags = emptyMap())
    }

    @JvmStatic
    public fun shutdown() {
        state = null
    }

    @JvmStatic
    public fun isInitialized(): Boolean = state != null

    private fun valueFor(key: String): String? = state?.flags?.get(key)?.value

    private fun ensureInitialized() {
        checkNotNull(state) { "FlagKit.initialize(context, config) must be called first" }
    }
}
