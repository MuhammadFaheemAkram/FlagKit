package dev.flagkit.sdk.model

/** Immutable value exposed by the public SDK API. */
public data class FeatureFlag(
    val key: String,
    val value: String,
    val type: FlagType,
    val source: FlagSource,
    val lastUpdated: Long,
)
