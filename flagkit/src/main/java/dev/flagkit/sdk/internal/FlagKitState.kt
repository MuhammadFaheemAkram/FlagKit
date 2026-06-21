package dev.flagkit.sdk.internal

import android.content.Context
import dev.flagkit.sdk.api.FlagKitConfig
import dev.flagkit.sdk.model.FeatureFlag

internal data class FlagKitState(
    val applicationContext: Context,
    val config: FlagKitConfig,
    val flags: Map<String, FeatureFlag> = emptyMap(),
)
